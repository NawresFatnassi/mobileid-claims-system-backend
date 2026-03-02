package com.mobileid.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private boolean success;
    private String message;
    private Object data;

    // Champs pour l'authentification Keycloak
    private String token;
    private String refreshToken;
    private Integer expiresIn;
    private String tokenType;

    public AuthResponse(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public AuthResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
}
