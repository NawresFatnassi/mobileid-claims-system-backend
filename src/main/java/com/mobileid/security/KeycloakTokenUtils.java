package com.mobileid.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.List;

/**
 * Utilitaire pour extraire les informations du token Keycloak
 */
@Component
public class KeycloakTokenUtils {

    /**
     * Récupère le token Keycloak du contexte de sécurité
     */
    public Jwt getToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt) {
            return (Jwt) authentication.getPrincipal();
        }
        return null;
    }

    /**
     * Récupère l'email de l'utilisateur depuis le token Keycloak
     */
    public String getEmail() {
        Jwt token = getToken();
        if (token != null) {
            return token.getClaimAsString("email");
        }
        return null;
    }

    /**
     * Récupère le prénom de l'utilisateur depuis le token Keycloak
     */
    public String getFirstName() {
        Jwt token = getToken();
        if (token != null) {
            return token.getClaimAsString("given_name");
        }
        return null;
    }

    /**
     * Récupère le nom de famille de l'utilisateur depuis le token Keycloak
     */
    public String getLastName() {
        Jwt token = getToken();
        if (token != null) {
            return token.getClaimAsString("family_name");
        }
        return null;
    }

    /**
     * Récupère tous les rôles de l'utilisateur (realm et client)
     */
    public List<String> getRoles() {
        Jwt token = getToken();
        if (token != null) {
            Map<String, Object> realmAccess = token.getClaim("realm_access");
            if (realmAccess != null && realmAccess.containsKey("roles")) {
                return (List<String>) realmAccess.get("roles");
            }
        }
        return List.of();
    }

    /**
     * Récupère le premier rôle de l'utilisateur (pour compatibilité)
     * Retourne le rôle personnalisé s'il existe (ex: "Super Administrateur", "Opérateur BRC")
     */
    public String getRole() {
        List<String> roles = getRoles();
        if (roles != null && !roles.isEmpty()) {
            // Chercher un rôle personnalisé (non-standard)
            return roles.stream()
                .filter(role -> !role.equals("offline_access") && !role.equals("default-roles-mobileid") && !role.equals("uma_authorization"))
                .findFirst()
                .orElse(roles.get(0));
        }
        return "USER";
    }

    /**
     * Vérifie si l'utilisateur a un rôle spécifique
     */
    public boolean hasRole(String role) {
        return getRoles().contains(role);
    }

    /**
     * Récupère l'identifiant Keycloak (sub)
     */
    public String getSubject() {
        Jwt token = getToken();
        if (token != null) {
            return token.getSubject();
        }
        return null;
    }
}
