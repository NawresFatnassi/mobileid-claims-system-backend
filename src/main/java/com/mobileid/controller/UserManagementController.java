package com.mobileid.controller;

import com.mobileid.document.UserProfile;
import com.mobileid.service.KeycloakService;
import com.mobileid.service.UserProfileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Contrôleur pour la gestion des utilisateurs par les administrateurs
 * Via Keycloak Admin API
 */
@RestController
@RequestMapping("/api/users")
@Slf4j
public class UserManagementController {

    private final KeycloakService keycloakService;
    private final UserProfileService userProfileService;

    public UserManagementController(KeycloakService keycloakService, UserProfileService userProfileService) {
        this.keycloakService = keycloakService;
        this.userProfileService = userProfileService;
    }

    /**
     * Vérifier si l'utilisateur a le rôle 'admin'
     * Gère plusieurs formats de rôles possibles de Keycloak
     */
    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            log.debug("❌ isAdmin(): Pas d'authentification trouvée");
            return false;
        }
        
        log.debug("🔍 isAdmin(): Rôles trouvés: {}", auth.getAuthorities());
        
        // Vérifier multiple formats possibles du rôle admin
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> {
                    String lowerRole = role.toLowerCase().trim();
                    return lowerRole.equals("admin") || 
                           lowerRole.equals("role_admin") ||
                           lowerRole.equals("administrateur") ||
                           lowerRole.contains("admin");
                });
    }

    /**
     * Récupérer la liste de tous les utilisateurs depuis Keycloak
     * GET /api/users
     * 
     * Accessible par les administrateurs
     */
    @GetMapping
    public ResponseEntity<?> getAllUsers() {
        try {
            // Récupérer tous les utilisateurs depuis Keycloak
            var users = keycloakService.getAllUsers();
            
            // Transformer en format attendu par le frontend
            List<Map<String, Object>> userList = users.stream()
                .map(user -> {
                    Map<String, Object> userData = new HashMap<>();
                    userData.put("id", user.getId());
                    userData.put("name", user.getFirstName() + " " + user.getLastName());
                    userData.put("email", user.getEmail());
                    userData.put("createdAt", user.getCreatedTimestamp());
                    
                    // Récupérer les rôles réels de l'utilisateur depuis Keycloak
                    List<String> userRoles = keycloakService.getUserRoles(user.getId());
                    
                    // Extraire le rôle principal (premier rôle non-default)
                    String role = "Utilisateur";
                    String keycloakRole = userRoles.stream()
                        .filter(r -> !r.equals("default-roles-mobileid") && 
                                     !r.equals("offline_access") && 
                                     !r.equals("uma_authorization"))
                        .findFirst()
                        .orElse("user");
                    
                    role = mapKeycloakRoleToFrontend(keycloakRole);
                    userData.put("role", role);
                    
                    // Avatar (première lettre du prénom)
                    String avatar = user.getFirstName() != null && !user.getFirstName().isEmpty() 
                        ? user.getFirstName().substring(0, 1).toUpperCase() 
                        : "U";
                    userData.put("avatar", avatar);
                    
                    return userData;
                })
                .toList();
            
            log.info("✅ {} utilisateurs récupérés depuis Keycloak", userList.size());
            return ResponseEntity.ok(new ApiResponse<>(true, "Utilisateurs récupérés avec succès", userList));
            
        } catch (Exception e) {
            log.error("❌ Erreur lors de la récupération des utilisateurs: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Erreur: " + e.getMessage(), null));
        }
    }

    /**
     * Créer un nouvel utilisateur dans Keycloak
     * POST /api/users/create
     * 
     * Accessible SEULEMENT par les administrateurs
     * 
     * Request Body:
     * {
     *   "firstName": "Fatima",
     *   "lastName": "Trabelski",
     *   "email": "fatima.trabelski@mobileid.tn",
     *   "role": "Opérateur BRC"
     * }
     * 
     * Rôles disponibles:
     * - "Opérateur BRC" → Keycloak role: operateur_brc
     * - "Responsable Niveau 2" → Keycloak role: responsable_n2
     * - "Développeur" → Keycloak role: developer
     * - "Administrateur" → Keycloak role: admin
     */
    @PostMapping("/create")
    public ResponseEntity<?> createUser(@RequestBody Map<String, String> payload) {
        
        // Vérification de sécurité: Seul l'admin peut créer des utilisateurs
        if (!isAdmin()) {
            log.warn("❌ Tentative non autorisée de création d'utilisateur");
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse<>(false, "Accès refusé. Seul l'administrateur peut créer des utilisateurs.", null));
        }
        
        try {
            // Extraction et validation des paramètres
            String firstName = (String) payload.getOrDefault("firstName", "");
            String lastName = (String) payload.getOrDefault("lastName", "");
            String email = (String) payload.getOrDefault("email", "");
            String role = (String) payload.getOrDefault("role", "");

            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || role.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "Tous les champs sont obligatoires (firstName, lastName, email, role)", null));
            }

            // Validation du format email
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "Format d'email invalide", null));
            }

            // Mapper le rôle frontend au rôle Keycloak
            String keycloakRole = mapFrontendRoleToKeycloak(role);
            
            // Générer un mot de passe provisoire aléatoire et sécurisé
            String tempPassword = generateTemporaryPassword();

            // Créer l'utilisateur dans Keycloak avec mot de passe temporaire
            String userId = keycloakService.createUser(
                    email,                                    // username = email
                    email,                                    // email
                    firstName,                                // firstName
                    lastName,                                 // lastName
                    tempPassword,                             // password temporaire
                    List.of(keycloakRole)                    // rôles à assigner
            );

            // Définir le mot de passe comme temporaire (force changement au 1er login)
            keycloakService.setUserPassword(userId, tempPassword, true);

            // Préparer la réponse avec les informations de création
            Map<String, String> responseData = new HashMap<>();
            responseData.put("userId", userId);
            responseData.put("email", email);
            responseData.put("firstName", firstName);
            responseData.put("lastName", lastName);
            responseData.put("role", role);
            responseData.put("keycloakRole", keycloakRole);
            responseData.put("tempPassword", tempPassword);
            responseData.put("message", "✅ Utilisateur créé avec succès dans Keycloak");

            log.info("✅ Nouvel utilisateur créé par l'administrateur: {} ({}) - Rôle: {}", 
                    email, userId, keycloakRole);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "Utilisateur créé avec succès", responseData));

        } catch (Exception e) {
            log.error("❌ Erreur lors de la création de l'utilisateur: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, 
                        "Erreur lors de la création: " + e.getMessage(), null));
        }
    }

    /**
     * Supprimer un utilisateur depuis Keycloak
     * DELETE /api/users/{userId}
     * 
     * Accessible SEULEMENT par les administrateurs
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable String userId) {
        
        // Vérification de sécurité
        if (!isAdmin()) {
            log.warn("❌ Tentative non autorisée de suppression d'utilisateur");
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse<>(false, "Accès refusé. Seul l'administrateur peut supprimer des utilisateurs.", null));
        }
        
        try {
            // Supprimer l'utilisateur via Keycloak Admin API
            keycloakService.deleteUser(userId);
            
            log.info("✅ Utilisateur {} supprimé avec succès", userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Utilisateur supprimé avec succès de Keycloak", null));
        } catch (Exception e) {
            log.error("❌ Erreur lors de la suppression de l'utilisateur {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Erreur lors de la suppression: " + e.getMessage(), null));
        }
    }

    /**
     * Mettre à jour le rôle d'un utilisateur
     * PATCH /api/users/{userId}/role
     * 
     * Accessible SEULEMENT par les administrateurs
     * 
     * Request Body:
     * {
     *   "role": "Développeur"
     * }
     */
    @PatchMapping("/{userId}/role")
    public ResponseEntity<?> updateUserRole(
            @PathVariable String userId,
            @RequestBody Map<String, String> payload) {
        
        // Vérification de sécurité
        if (!isAdmin()) {
            log.warn("❌ Tentative non autorisée de modification de rôle");
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse<>(false, "Accès refusé. Seul l'administrateur peut modifier les rôles.", null));
        }
        
        try {
            String newRole = payload.get("role");
            
            if (newRole == null || newRole.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "Le rôle ne peut pas être vide", null));
            }
            
            // Mapper le rôle frontend vers le rôle Keycloak
            String keycloakRole = mapFrontendRoleToKeycloak(newRole);
            
            // Mettre à jour le rôle dans Keycloak
            keycloakService.updateUserRole(userId, keycloakRole);
            
            log.info("✅ Rôle de l'utilisateur {} mis à jour vers {}", userId, keycloakRole);
            return ResponseEntity.ok(new ApiResponse<>(true, "Rôle mis à jour avec succès", null));
        } catch (Exception e) {
            log.error("❌ Erreur lors de la mise à jour du rôle de l'utilisateur {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Erreur lors de la mise à jour: " + e.getMessage(), null));
        }
    }

    /**
     * Mettre à jour les informations d'un utilisateur
     * PUT /api/users/{userId}
     * 
     * Accessible SEULEMENT par les administrateurs
     * 
     * Request Body:
     * {
     *   "firstName": "Ahmed",
     *   "lastName": "Ben Ali",
     *   "email": "ahmed@mobileid.tn",
     *   "role": "Développeur"
     * }
     */
    @PutMapping("/{userId}")
    public ResponseEntity<?> updateUser(
            @PathVariable String userId,
            @RequestBody Map<String, String> payload) {
        
        // Vérification de sécurité
        if (!isAdmin()) {
            log.warn("❌ Tentative non autorisée de modification d'utilisateur");
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse<>(false, "Accès refusé. Seul l'administrateur peut modifier les utilisateurs.", null));
        }
        
        try {
            String firstName = payload.get("firstName");
            String lastName = payload.get("lastName");
            String email = payload.get("email");
            String role = payload.get("role");
            
            // Mettre à jour les informations de base dans Keycloak
            if (firstName != null || lastName != null || email != null) {
                keycloakService.updateUserInfo(userId, firstName, lastName, email);
            }
            
            // Mettre à jour le rôle si fourni
            if (role != null && !role.trim().isEmpty()) {
                String keycloakRole = mapFrontendRoleToKeycloak(role);
                keycloakService.updateUserRole(userId, keycloakRole);
            }
            
            // 🔄 SYNCHRONISATION AUTOMATIQUE avec MongoDB user_profiles
            syncUserProfileWithKeycloak(userId, firstName, lastName, email, role);
            
            log.info("✅ Utilisateur {} mis à jour avec succès dans Keycloak et MongoDB", userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Utilisateur mis à jour avec succès", null));
        } catch (Exception e) {
            log.error("❌ Erreur lors de la mise à jour de l'utilisateur {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Erreur lors de la mise à jour: " + e.getMessage(), null));
        }
    }

    /**
     * Mapper les rôles frontend aux rôles Keycloak
     * Rôles Keycloak réels dans la Realm: admin, operator, responsable_n2, developer
     */
    private String mapFrontendRoleToKeycloak(String frontendRole) {
        return switch (frontendRole) {
            case "Opérateur BRC" -> "operator";
            case "Responsable Niveau 2" -> "responsable_n2";
            case "Développeur" -> "developer";
            case "Administrateur" -> "admin";
            default -> frontendRole.toLowerCase().replace(" ", "_");
        };
    }

    /**
     * Mapper les rôles Keycloak vers les rôles frontend (inverse)
     */
    private String mapKeycloakRoleToFrontend(String keycloakRole) {
        return switch (keycloakRole) {
            case "operator" -> "Opérateur BRC";
            case "responsable_n2" -> "Responsable Niveau 2";
            case "developer" -> "Développeur";
            case "admin" -> "Administrateur";
            default -> keycloakRole;
        };
    }

    /**
     * Générer un mot de passe provisoire aléatoire et sécurisé
     * Format: Au moins 1 majuscule, 1 minuscule, 1 chiffre, 1 caractère spécial + 8 caractères aléatoires
     */
    private String generateTemporaryPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        StringBuilder password = new StringBuilder();
        java.util.Random random = new java.util.Random();

        // Au moins 1 majuscule
        password.append((char) ('A' + random.nextInt(26)));
        // Au moins 1 minuscule
        password.append((char) ('a' + random.nextInt(26)));
        // Au moins 1 chiffre
        password.append((char) ('0' + random.nextInt(10)));
        // Au moins 1 caractère spécial
        password.append("!@#$%".charAt(random.nextInt(5)));

        // Ajouter 8 caractères aléatoires supplémentaires
        for (int i = 0; i < 8; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }

        return password.toString();
    }

    /**
     * Synchronise le profil utilisateur dans MongoDB après modification dans Keycloak
     * Cela permet d'avoir les données à jour dans user_profiles sans attendre la prochaine connexion
     */
    private void syncUserProfileWithKeycloak(String keycloakId, String firstName, String lastName, String email, String role) {
        try {
            // Récupérer le profil existant dans MongoDB
            Optional<UserProfile> existingProfile = userProfileService.findByKeycloakId(keycloakId);
            
            if (existingProfile.isPresent()) {
                UserProfile profile = existingProfile.get();
                
                // Mettre à jour les champs modifiés
                if (firstName != null) {
                    profile.setFirstName(firstName);
                }
                if (lastName != null) {
                    profile.setLastName(lastName);
                }
                if (firstName != null || lastName != null) {
                    // Mettre à jour fullName si prénom ou nom changé
                    String newFirstName = firstName != null ? firstName : profile.getFirstName();
                    String newLastName = lastName != null ? lastName : profile.getLastName();
                    profile.setFullName(newFirstName + " " + newLastName);
                }
                if (email != null) {
                    profile.setEmail(email);
                }
                if (role != null) {
                    // Convertir le rôle unique en liste (Keycloak utilise une liste de rôles)
                    profile.setRoles(List.of(role));
                }
                
                // Sauvegarder dans MongoDB
                userProfileService.saveOrUpdateProfile(profile);
                
                log.info("🔄 Profil MongoDB synchronisé pour l'utilisateur {}", keycloakId);
            } else {
                log.debug("ℹ️ Profil MongoDB non trouvé pour {} (sera créé à la prochaine connexion)", keycloakId);
            }
        } catch (Exception e) {
            // Ne pas bloquer la requête si la synchro MongoDB échoue
            log.warn("⚠️ Impossible de synchroniser MongoDB pour {}: {}", keycloakId, e.getMessage());
        }
    }

    /**
     * Classe interne pour les réponses API standardisées
     */
    public static class ApiResponse<T> {
        public boolean success;
        public String message;
        public T data;

        public ApiResponse(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
    }
}
