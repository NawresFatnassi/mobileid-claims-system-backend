package com.mobileid.service;

import com.mobileid.document.Claim;
import com.mobileid.document.Notification;
import com.mobileid.repository.ClaimRepository;
import com.mobileid.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NotificationService {
    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private EmailService emailService;

    /**
     * Transfère la notification au citoyen et envoie un email
     */
    public Notification transferToCitizenAndSendEmail(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification == null) return null;
        notification.setTransferredToCitizen(true);
        notification.setTransferredAt(new java.util.Date());
        notificationRepository.save(notification);

        // Récupérer l'email du citoyen depuis la réclamation liée
        String citizenEmail = null;
        if (notification.getClaimId() != null) {
            Claim claim = claimRepository.findById(notification.getClaimId()).orElse(null);
            if (claim != null) {
                citizenEmail = claim.getEmail();
            }
        }
        // Fallback sur recipientEmail si besoin
        if (citizenEmail == null) {
            citizenEmail = notification.getRecipientEmail();
        }
        if (citizenEmail != null && !citizenEmail.isEmpty()) {
            String subject = "Votre réclamation " + notification.getClaimId() + " a été traitée";
            String message = "Bonjour,\nVotre réclamation " + notification.getClaimId() + " concernant \"" + notification.getClaimCategory() + "\" a été traitée. " + notification.getResolution() + "\nNous vous remercions de votre patience et de votre compréhension. Cordialement, Équipe MobileID";
            emailService.sendSimpleEmail(citizenEmail, subject, message);
        }
        return notification;
    }

    public Notification save(Notification notification) {
        return notificationRepository.save(notification);
    }

    public List<Notification> getNotificationsForOperator(String operatorEmail) {
        return notificationRepository.findByOperatorEmail(operatorEmail);
    }

    public void markAsRead(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
    }

    public List<Notification> getNotificationsByRecipient(String recipientEmail) {
        return notificationRepository.findByRecipientEmail(recipientEmail);
    }
}
