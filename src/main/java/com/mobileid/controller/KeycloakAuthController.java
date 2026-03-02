package com.mobileid.controller;

import com.mobileid.dto.AuthResponse;
import com.mobileid.dto.LoginRequest;
import com.mobileid.service.KeycloakService;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Contrôleur pour l'authentification via Keycloak
 */
@RestController
@RequestMapping("/api/keycloak")
@Slf4j
public class KeycloakAuthController {

    private final KeycloakService keycloakService;
    private final RestTemplate restTemplate;

    @Value("${app.keycloak.base-url}")
    private String keycloakBaseUrl;

    @Value("${app.keycloak.realm}")
    private String realm;

    @Value("${app.keycloak.client-id}")
    private String clientId;

    @Value("${app.keycloak.client-secret}")
    private String clientSecret;

    public KeycloakAuthController(KeycloakService keycloakService) {
        this.keycloakService = keycloakService;
        this.restTemplate = new RestTemplate();
    }

    /**
     * Authentification avec Keycloak
     * Obtient un token JWT depuis Keycloak
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            String tokenUrl = String.format("%s/realms/%s/protocol/openid-connect/token",
                keycloakBaseUrl, realm);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
            requestBody.add("grant_type", "password");
            requestBody.add("client_id", clientId);
            requestBody.add("client_secret", clientSecret);
            requestBody.add("username", loginRequest.getEmail());
            requestBody.add("password", loginRequest.getPassword());

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, request, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> tokenResponse = response.getBody();

                AuthResponse authResponse = AuthResponse.builder()
                    .token((String) tokenResponse.get("access_token"))
                    .refreshToken((String) tokenResponse.get("refresh_token"))
                    .expiresIn((Integer) tokenResponse.get("expires_in"))
                    .tokenType((String) tokenResponse.get("token_type"))
                    .build();

                return ResponseEntity.ok(authResponse);
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Échec de l'authentification"));

        } catch (Exception e) {
            log.error("Erreur lors de l'authentification: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Identifiants invalides"));
        }
    }

    /**
     * Rafraîchir le token JWT
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        try {
            String refreshToken = request.get("refreshToken");
            if (refreshToken == null || refreshToken.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Refresh token requis"));
            }

            String tokenUrl = String.format("%s/realms/%s/protocol/openid-connect/token",
                keycloakBaseUrl, realm);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
            requestBody.add("grant_type", "refresh_token");
            requestBody.add("client_id", clientId);
            requestBody.add("client_secret", clientSecret);
            requestBody.add("refresh_token", refreshToken);

            HttpEntity<MultiValueMap<String, String>> httpRequest = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, httpRequest, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return ResponseEntity.ok(response.getBody());
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Échec du rafraîchissement du token"));

        } catch (Exception e) {
            log.error("Erreur lors du rafraîchissement du token: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Refresh token invalide"));
        }
    }

    /**
     * Déconnexion
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody Map<String, String> request) {
        try {
            String refreshToken = request.get("refreshToken");
            if (refreshToken == null || refreshToken.isEmpty()) {
                return ResponseEntity.ok(Map.of("message", "Déconnexion réussie"));
            }

            String logoutUrl = String.format("%s/realms/%s/protocol/openid-connect/logout",
                keycloakBaseUrl, realm);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
            requestBody.add("client_id", clientId);
            requestBody.add("client_secret", clientSecret);
            requestBody.add("refresh_token", refreshToken);

            HttpEntity<MultiValueMap<String, String>> httpRequest = new HttpEntity<>(requestBody, headers);

            restTemplate.postForEntity(logoutUrl, httpRequest, String.class);

            return ResponseEntity.ok(Map.of("message", "Déconnexion réussie"));

        } catch (Exception e) {
            log.error("Erreur lors de la déconnexion: {}", e.getMessage(), e);
            return ResponseEntity.ok(Map.of("message", "Déconnexion réussie"));
        }
    }

    /**
     * Créer un nouvel utilisateur dans Keycloak
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String email = request.get("email");
            String password = request.get("password");
            String firstName = request.get("firstName");
            String lastName = request.get("lastName");

            if (username == null || email == null || password == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Username, email et password sont requis"));
            }

            // Vérifier si l'utilisateur existe déjà
            UserRepresentation existingUser = keycloakService.getUserByEmail(email);
            if (existingUser != null) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Un utilisateur avec cet email existe déjà"));
            }

            // Créer l'utilisateur avec le rôle USER par défaut
            String userId = keycloakService.createUser(
                username,
                email,
                firstName != null ? firstName : "",
                lastName != null ? lastName : "",
                password,
                Collections.singletonList("USER")
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                    "message", "Utilisateur créé avec succès",
                    "userId", userId
                ));

        } catch (Exception e) {
            log.error("Erreur lors de l'inscription: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Erreur lors de la création de l'utilisateur: " + e.getMessage()));
        }
    }

    /**
     * Obtenir les informations de l'utilisateur connecté
     */
    @GetMapping("/userinfo")
    public ResponseEntity<?> getUserInfo(Authentication authentication) {
        try {
            if (authentication == null || !(authentication.getPrincipal() instanceof Jwt)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Non authentifié"));
            }

            Jwt jwt = (Jwt) authentication.getPrincipal();

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("sub", jwt.getSubject());
            userInfo.put("email", jwt.getClaim("email"));
            userInfo.put("preferred_username", jwt.getClaim("preferred_username"));
            userInfo.put("given_name", jwt.getClaim("given_name"));
            userInfo.put("family_name", jwt.getClaim("family_name"));
            userInfo.put("name", jwt.getClaim("name"));

            List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
            userInfo.put("roles", roles);

            return ResponseEntity.ok(userInfo);

        } catch (Exception e) {
            log.error("Erreur lors de la récupération des informations utilisateur: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Erreur lors de la récupération des informations"));
        }
    }
}
