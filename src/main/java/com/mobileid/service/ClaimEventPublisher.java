package com.mobileid.service;

import com.mobileid.document.Claim;
import com.mobileid.dto.ClaimEvent;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class ClaimEventPublisher {

    public void publish(String type, Claim claim) {
        if (claim == null) {
            return;
        }

        ClaimEvent event = new ClaimEvent(
                type,
                claim.getId(),
                claim.getStatus() != null ? claim.getStatus().name() : null,
                claim.getAssignedTo(),
                claim.getOperatorEmail(),
                claim.getLevel() != null ? claim.getLevel().name() : null,
                claim.getCategory() != null ? claim.getCategory().getDisplayName() : null,
                claim.getResolution(),
                null,
                null,
                OffsetDateTime.now().toString()
        );

        // Publication d'événement via WebSocket ou système de notification (à implémenter)
        // Les événements sont maintenant gérés via les contrôleurs et services
    }

    public void publishReturnToOperator(Claim claim, String senderEmail) {
        if (claim == null) {
            return;
        }

        ClaimEvent event = new ClaimEvent(
                "CLAIM_RETURNED_TO_OPERATOR",
                claim.getId(),
                claim.getStatus() != null ? claim.getStatus().name() : null,
                claim.getAssignedTo(),
                claim.getOperatorEmail(),
                claim.getLevel() != null ? claim.getLevel().name() : null,
                claim.getCategory() != null ? claim.getCategory().getDisplayName() : null,
                claim.getResolution(),
                "Responsable Niveau 2",
                senderEmail,
                OffsetDateTime.now().toString()
        );

        // Publication d'événement via WebSocket ou système de notification (à implémenter)
        // Les événements sont maintenant gérés via les contrôleurs et services
    }
}