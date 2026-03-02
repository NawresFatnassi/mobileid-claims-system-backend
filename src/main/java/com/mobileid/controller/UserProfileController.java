package com.mobileid.controller;

import com.mobileid.document.UserProfile;
import com.mobileid.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserProfileController {

    private final UserProfileService userProfileService;

    /**
     * Sauvegarde ou met à jour le profil utilisateur
     *
     * @param profile le profil utilisateur à sauvegarder
     * @return la réponse contenant le profil sauvegardé
     */
    @PostMapping("/profile")
    public ResponseEntity<?> saveProfile(@RequestBody UserProfile profile) {
        try {
            log.info("Demande de sauvegarde du profil utilisateur: {}", profile.getKeycloakId());
            UserProfile saved = userProfileService.saveOrUpdateProfile(profile);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", saved);
            response.put("message", "Profil utilisateur sauvegardé avec succès");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Erreur de validation: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", "Erreur de validation: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            log.error("Erreur lors de la sauvegarde du profil: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", "Erreur lors de la sauvegarde: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Récupère le profil utilisateur par son identifiant Keycloak
     *
     * @param keycloakId l'identifiant Keycloak
     * @return le profil utilisateur trouvé
     */
    @GetMapping("/profile/{keycloakId}")
    public ResponseEntity<?> getProfile(@PathVariable String keycloakId) {
        try {
            log.info("Récupération du profil utilisateur: {}", keycloakId);
            Optional<UserProfile> profile = userProfileService.getProfileByKeycloakId(keycloakId);
            if (profile.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("data", profile.get());
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("error", "Profil utilisateur non trouvé");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            log.error("Erreur lors de la récupération du profil: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", "Erreur lors de la récupération: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Récupère le profil utilisateur par son email
     *
     * @param email l'adresse email
     * @return le profil utilisateur trouvé
     */
    @GetMapping("/profile/email/{email}")
    public ResponseEntity<?> getProfileByEmail(@PathVariable String email) {
        try {
            log.info("Récupération du profil utilisateur par email: {}", email);
            Optional<UserProfile> profile = userProfileService.getProfileByEmail(email);
            if (profile.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("data", profile.get());
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("error", "Profil utilisateur non trouvé");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            log.error("Erreur lors de la récupération du profil par email: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", "Erreur lors de la récupération: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Supprime le profil utilisateur
     *
     * @param keycloakId l'identifiant Keycloak
     * @return la réponse de suppression
     */
    @DeleteMapping("/profile/{keycloakId}")
    public ResponseEntity<?> deleteProfile(@PathVariable String keycloakId) {
        try {
            log.info("Suppression du profil utilisateur: {}", keycloakId);
            userProfileService.deleteProfile(keycloakId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Profil utilisateur supprimé avec succès");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du profil: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", "Erreur lors de la suppression: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
