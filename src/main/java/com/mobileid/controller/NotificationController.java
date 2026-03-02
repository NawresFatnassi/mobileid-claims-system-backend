package com.mobileid.controller;

import com.mobileid.document.Notification;
import com.mobileid.service.NotificationService;
import com.mobileid.service.EmailService;
import com.mobileid.document.Claim;
import com.mobileid.repository.ClaimRepository;
import com.mobileid.websocket.ChatMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    @Autowired
    private NotificationService notificationService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Endpoint pour transférer une notification au citoyen et envoyer un email
     */
    @PostMapping("/{id}/transfer-to-citizen")
    public Notification transferToCitizen(@PathVariable String id) {
        Notification notification = notificationService.transferToCitizenAndSendEmail(id);
        return notification;
    }

    @PostMapping
    public Notification createNotification(@RequestBody Notification notification, @RequestParam String recipientEmail) {
        notification.setRecipientEmail(recipientEmail);
        return notificationService.save(notification);
    }

    @GetMapping("/operator/{email}")
    public List<Notification> getNotificationsForOperator(@PathVariable String email) {
        return notificationService.getNotificationsForOperator(email);
    }

    // Endpoint pour récupérer les notifications par destinataire
    @GetMapping("/recipient/{email}")
    public List<Notification> getNotificationsByRecipient(@PathVariable String email) {
        return notificationService.getNotificationsByRecipient(email);
    }

    @PatchMapping("/{id}/read")
    public void markAsRead(@PathVariable String id) {
        notificationService.markAsRead(id);
    }

    /**
     * Endpoint pour envoyer une notification via STOMP
     */
    @PostMapping("/send/{email}")
    public String sendNotification(@PathVariable String email, @RequestBody ChatMessage message) {
        try {
            messagingTemplate.convertAndSendToUser(
                email,
                "/queue/notifications",
                message
            );
            return "Notification envoyée à " + email;
        } catch (Exception e) {
            return "Erreur lors de l'envoi de la notification: " + e.getMessage();
        }
    }
}
