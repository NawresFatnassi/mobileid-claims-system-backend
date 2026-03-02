package com.mobileid.dto;

/**
 * DTO pour retourner une reclamation a l'operateur apres resolution N2
 */
public class ReturnToOperatorRequest {
    private String resolution;

    public ReturnToOperatorRequest() {}

    public ReturnToOperatorRequest(String resolution) {
        this.resolution = resolution;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }
}
