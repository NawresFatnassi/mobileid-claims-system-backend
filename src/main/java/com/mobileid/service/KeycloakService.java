package com.mobileid.service;

import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.ws.rs.core.Response;
import java.util.Collections;
import java.util.List;

/**
 * Service pour gérer les utilisateurs Keycloak
 * Fournit des méthodes pour créer, récupérer, mettre à jour et supprimer des utilisateurs
 */
@Service
@Slf4j
public class KeycloakService {

    private final Keycloak keycloak;

    @Value("${app.keycloak.realm}")
    private String realm;

    public KeycloakService(Keycloak keycloak) {
        this.keycloak = keycloak;
    }

    /**
     * Obtient la ressource du realm configuré
     * @return RealmResource
     */
    private RealmResource getRealmResource() {
        return keycloak.realm(realm);
    }

    /**
     * Obtient la ressource des utilisateurs
     * @return UsersResource
     */
    private UsersResource getUsersResource() {
        return getRealmResource().users();
    }

    /**
     * Crée un nouvel utilisateur dans Keycloak
     * @param username Nom d'utilisateur
     * @param email Email de l'utilisateur
     * @param firstName Prénom
     * @param lastName Nom
     * @param password Mot de passe
     * @param roles Liste des rôles à assigner
     * @return ID de l'utilisateur créé
     */
    public String createUser(String username, String email, String firstName,
                           String lastName, String password, List<String> roles) {
        try {
            UserRepresentation user = new UserRepresentation();
            user.setUsername(username);
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEnabled(true);
            user.setEmailVerified(true);

            // Créer l'utilisateur
            Response response = getUsersResource().create(user);

            if (response.getStatus() == 201) {
                String userId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
                log.info("Utilisateur créé avec succès: {}", userId);

                // Définir le mot de passe
                setUserPassword(userId, password, false);

                // Assigner les rôles
                if (roles != null && !roles.isEmpty()) {
                    assignRolesToUser(userId, roles);
                }

                response.close();
                return userId;
            } else {
                log.error("Échec de la création de l'utilisateur. Statut: {}", response.getStatus());
                response.close();
                throw new RuntimeException("Échec de la création de l'utilisateur");
            }
        } catch (Exception e) {
            log.error("Erreur lors de la création de l'utilisateur: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur lors de la création de l'utilisateur: " + e.getMessage());
        }
    }

    /**
     * Définit le mot de passe d'un utilisateur
     * @param userId ID de l'utilisateur
     * @param password Nouveau mot de passe
     * @param temporary Si true, l'utilisateur devra changer son mot de passe à la prochaine connexion
     */
    public void setUserPassword(String userId, String password, boolean temporary) {
        try {
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(password);
            credential.setTemporary(temporary);

            UserResource userResource = getUsersResource().get(userId);
            userResource.resetPassword(credential);
            log.info("Mot de passe défini pour l'utilisateur: {}", userId);
        } catch (Exception e) {
            log.error("Erreur lors de la définition du mot de passe: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur lors de la définition du mot de passe");
        }
    }

    /**
     * Assigne des rôles à un utilisateur
     * @param userId ID de l'utilisateur
     * @param roleNames Liste des noms de rôles
     */
    public void assignRolesToUser(String userId, List<String> roleNames) {
        try {
            UserResource userResource = getUsersResource().get(userId);
            RealmResource realmResource = getRealmResource();

            for (String roleName : roleNames) {
                RoleRepresentation role = realmResource.roles().get(roleName).toRepresentation();
                userResource.roles().realmLevel().add(Collections.singletonList(role));
            }
            log.info("Rôles assignés à l'utilisateur {}: {}", userId, roleNames);
        } catch (Exception e) {
            log.error("Erreur lors de l'assignation des rôles: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur lors de l'assignation des rôles");
        }
    }

    /**
     * Recherche un utilisateur par son nom d'utilisateur
     * @param username Nom d'utilisateur
     * @return UserRepresentation ou null si non trouvé
     */
    public UserRepresentation getUserByUsername(String username) {
        try {
            List<UserRepresentation> users = getUsersResource().search(username, true);
            return users.isEmpty() ? null : users.get(0);
        } catch (Exception e) {
            log.error("Erreur lors de la recherche de l'utilisateur: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Recherche un utilisateur par son email
     * @param email Email de l'utilisateur
     * @return UserRepresentation ou null si non trouvé
     */
    public UserRepresentation getUserByEmail(String email) {
        try {
            List<UserRepresentation> users = getUsersResource().search(null, null, null, email, 0, 1);
            return users.isEmpty() ? null : users.get(0);
        } catch (Exception e) {
            log.error("Erreur lors de la recherche de l'utilisateur par email: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Active ou désactive un utilisateur
     * @param userId ID de l'utilisateur
     * @param enabled true pour activer, false pour désactiver
     */
    public void setUserEnabled(String userId, boolean enabled) {
        try {
            UserResource userResource = getUsersResource().get(userId);
            UserRepresentation user = userResource.toRepresentation();
            user.setEnabled(enabled);
            userResource.update(user);
            log.info("Utilisateur {} {}", userId, enabled ? "activé" : "désactivé");
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour du statut de l'utilisateur: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur lors de la mise à jour du statut de l'utilisateur");
        }
    }

    /**
     * Obtient tous les utilisateurs
     * @return Liste des utilisateurs
     */
    public List<UserRepresentation> getAllUsers() {
        try {
            return getUsersResource().list();
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des utilisateurs: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur lors de la récupération des utilisateurs");
        }
    }

    /**
     * Obtient les rôles d'un utilisateur
     * @param userId ID de l'utilisateur
     * @return Liste des noms de rôles
     */
    public List<String> getUserRoles(String userId) {
        try {
            UserResource userResource = getUsersResource().get(userId);
            return userResource.roles().realmLevel().listEffective().stream()
                .map(RoleRepresentation::getName)
                .toList();
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des rôles de l'utilisateur {}: {}", userId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    /**
     * Supprimer un utilisateur de Keycloak
     * @param userId ID de l'utilisateur à supprimer
     */
    public void deleteUser(String userId) {
        try {
            getUsersResource().delete(userId);
            log.info("✅ Utilisateur {} supprimé de Keycloak", userId);
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de l'utilisateur {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Erreur lors de la suppression de l'utilisateur");
        }
    }

    /**
     * Mettre à jour les informations d'un utilisateur
     * @param userId ID de l'utilisateur
     * @param firstName Prénom
     * @param lastName Nom
     * @param email Email
     */
    public void updateUserInfo(String userId, String firstName, String lastName, String email) {
        try {
            UserResource userResource = getUsersResource().get(userId);
            UserRepresentation user = userResource.toRepresentation();
            
            if (firstName != null) user.setFirstName(firstName);
            if (lastName != null) user.setLastName(lastName);
            if (email != null) user.setEmail(email);
            
            userResource.update(user);
            log.info("✅ Informations utilisateur {} mises à jour", userId);
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour de l'utilisateur {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Erreur lors de la mise à jour de l'utilisateur");
        }
    }

    /**
     * Mettre à jour le rôle d'un utilisateur
     * @param userId ID de l'utilisateur
     * @param newRoleName Nom du nouveau rôle
     */
    public void updateUserRole(String userId, String newRoleName) {
        try {
            UserResource userResource = getUsersResource().get(userId);
            
            // Récupérer tous les rôles actuels de l'utilisateur
            List<RoleRepresentation> currentRoles = userResource.roles().realmLevel().listEffective();
            
            // Retirer tous les rôles personnalisés (garder seulement les rôles système)
            List<RoleRepresentation> rolesToRemove = currentRoles.stream()
                .filter(role -> !role.getName().startsWith("default-") && 
                               !role.getName().equals("offline_access") && 
                               !role.getName().equals("uma_authorization"))
                .toList();
            
            if (!rolesToRemove.isEmpty()) {
                userResource.roles().realmLevel().remove(rolesToRemove);
            }
            
            // Ajouter le nouveau rôle
            RoleRepresentation newRole = getRealmResource().roles().get(newRoleName).toRepresentation();
            userResource.roles().realmLevel().add(Collections.singletonList(newRole));
            
            log.info("✅ Rôle de l'utilisateur {} mis à jour vers {}", userId, newRoleName);
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour du rôle de l'utilisateur {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Erreur lors de la mise à jour du rôle");
        }
    }
}
