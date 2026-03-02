package com.mobileid.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

/**
 * Service pour gérer les emails
 * Confirmations de réception, réponses aux citoyens, notifications
 */
@Service
@Slf4j
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.from:reclamations@mobileid.tn}")
    private String fromEmail;

    /**
     * Envoyer un email simple
     */
    @Async
    public void sendSimpleEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            log.info("✅ Email envoyé - To: {} - Subject: {}", to, subject);
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'envoi du email à {}: {}", to, e.getMessage());
        }
    }

    /**
     * Envoyer un email HTML
     */
    @Async
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("✅ Email HTML envoyé - To: {} - Subject: {}", to, subject);
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'envoi du email HTML à {}: {}", to, e.getMessage());
        }
    }

    /**
     * Confirmer la réception d'une réclamation au citoyen
     */
    @Async
    public void sendClaimConfirmation(String citizenEmail, String citizenName, String claimId, String description) {
        try {
            // Template HTML bilingue (Français + Arabe)
            String subject = "Confirmation de réception de votre réclamation - تأكيد استقبال شكواك";
            
            String htmlContent = buildClaimConfirmationTemplate(citizenName, claimId, description);
            
            sendHtmlEmail(citizenEmail, subject, htmlContent);
            log.info("📧 Confirmation de réclamation envoyée - Claim: {} - Citizen: {}", claimId, citizenEmail);
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'envoi de la confirmation: {}", e.getMessage());
        }
    }

    /**
     * Envoyer une réponse au citoyen
     */
    @Async
    public void sendClaimResponse(String citizenEmail, String citizenName, String claimId, String response) {
        try {
            String subject = "Réponse à votre réclamation - رد على شكواك";
            String htmlContent = buildClaimResponseTemplate(citizenName, claimId, response);
            
            sendHtmlEmail(citizenEmail, subject, htmlContent);
            log.info("📧 Réponse à réclamation envoyée - Claim: {} - Citizen: {}", claimId, citizenEmail);
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'envoi de la réponse: {}", e.getMessage());
        }
    }

    /**
     * Notifier un N2 (manager) d'une nouvelle assignation
     */
    @Async
    public void notifyN2Assignment(String n2Email, String claimId, String citizenName, String description) {
        try {
            String subject = "Nouvelle réclamation assignée - رسالة جديدة مسندة";
            String htmlContent = buildN2NotificationTemplate(claimId, citizenName, description);
            
            sendHtmlEmail(n2Email, subject, htmlContent);
            log.info("📧 Notification N2 envoyée - Claim: {} - N2: {}", claimId, n2Email);
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'envoi de la notification: {}", e.getMessage());
        }
    }

    /**
     * Notifier un développeur d'une nouvelle assignation escalade
     */
    @Async
    public void notifyDeveloperAssignment(String developerEmail, String claimId, String citizenName, 
                                         String category, String level) {
        try {
            String subject = "Bugfix assigné - Escalade technique requis";
            String htmlContent = buildDeveloperNotificationTemplate(claimId, citizenName, category, level);
            
            sendHtmlEmail(developerEmail, subject, htmlContent);
            log.info("📧 Notification Développeur envoyée - Claim: {} - Dev: {}", claimId, developerEmail);
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'envoi de la notification développeur: {}", e.getMessage());
        }
    }

    /**
     * Template HTML pour la confirmation de réclamation
     */
    private String buildClaimConfirmationTemplate(String citizenName, String claimId, String description) {
        return "<!DOCTYPE html>" +
                "<html dir='ltr'>" +
                "<head><meta charset='UTF-8'><style>body{font-family:Arial,sans-serif;}</style></head>" +
                "<body>" +
                "<div style='max-width:600px;margin:0 auto;padding:20px;border:1px solid #ddd;border-radius:5px;'>" +
                "<h2>Confirmation de réception</h2>" +
                "<p>Cher(e) " + citizenName + ",</p>" +
                "<p>Nous confirmons la réception de votre réclamation avec le numéro: <strong>" + claimId + "</strong></p>" +
                "<p><strong>Description:</strong></p>" +
                "<p>" + description + "</p>" +
                "<p>Votre réclamation a été enregistrée dans notre système et est en cours de traitement.</p>" +
                "<p>Nous vous répondrons dans les meilleurs délais.</p>" +
                "<hr/>" +
                "<div style='text-align:right;direction:rtl;'>" +
                "<h3>تأكيد الاستقبال</h3>" +
                "<p>عزيزي(عزيزتي) " + citizenName + ",</p>" +
                "<p>نأكد استقبالنا لشكواك برقم: <strong>" + claimId + "</strong></p>" +
                "<p>تم تسجيل شكواك في نظامنا وجاري معالجتها.</p>" +
                "<p>سنرد عليك في أقرب وقت ممكن.</p>" +
                "</div>" +
                "<hr/>" +
                "<p style='color:#666;font-size:12px;'>جمهورية تونس العامة - وزارة الاتصالات / République Tunisienne - Ministère des Communications</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }

    /**
     * Template HTML pour la réponse à une réclamation
     */
    private String buildClaimResponseTemplate(String citizenName, String claimId, String response) {
        return "<!DOCTYPE html>" +
                "<html dir='ltr'>" +
                "<head><meta charset='UTF-8'><style>body{font-family:Arial,sans-serif;}</style></head>" +
                "<body>" +
                "<div style='max-width:600px;margin:0 auto;padding:20px;border:1px solid #ddd;border-radius:5px;background:#f5f5f5;'>" +
                "<div style='background:white;padding:20px;border-radius:5px;'>" +
                "<h2 style='color:#1a73e8;'>Réponse à votre réclamation</h2>" +
                "<p>Cher(e) " + citizenName + ",</p>" +
                "<p>Voici la réponse à votre réclamation <strong>" + claimId + "</strong></p>" +
                "<div style='background:#f0f0f0;padding:15px;border-left:4px solid #1a73e8;margin:20px 0;'>" +
                "<p>" + response + "</p>" +
                "</div>" +
                "<p>Nous espérons que cette réponse a pu résoudre votre problème.</p>" +
                "<p>Si vous avez d'autres questions, n'hésitez pas à nous contacter.</p>" +
                "</div>" +
                "<hr/>" +
                "<div style='text-align:right;direction:rtl;background:white;padding:20px;margin-top:20px;border-radius:5px;'>" +
                "<h3 style='color:#1a73e8;'>رد على شكواك</h3>" +
                "<p>عزيزي(عزيزتي) " + citizenName + ",</p>" +
                "<p>إليك الرد على شكواك <strong>" + claimId + "</strong></p>" +
                "<div style='background:#f0f0f0;padding:15px;border-right:4px solid #1a73e8;margin:20px 0;'>" +
                "<p>" + response + "</p>" +
                "</div>" +
                "</div>" +
                "<hr/>" +
                "<p style='color:#666;font-size:12px;text-align:center;'>جمهورية تونس العامة - وزارة الاتصالات</p>" +
                "</body>" +
                "</html>";
    }

    /**
     * Template pour notification N2
     */
    private String buildN2NotificationTemplate(String claimId, String citizenName, String description) {
        return "<!DOCTYPE html>" +
                "<html><head><meta charset='UTF-8'><style>body{font-family:Arial,sans-serif;}</style></head>" +
                "<body>" +
                "<div style='max-width:600px;margin:0 auto;padding:20px;border:1px solid #ff6b6b;border-radius:5px;'>" +
                "<h2 style='color:#ff6b6b;'>⚠️ Nouvelle réclamation assignée</h2>" +
                "<p>Une nouvelle réclamation a été assignée pour vous.</p>" +
                "<table style='width:100%;border-collapse:collapse;'>" +
                "<tr><td style='padding:10px;border:1px solid #ddd;'><strong>ID Réclamation:</strong></td>" +
                "<td style='padding:10px;border:1px solid #ddd;'><strong>" + claimId + "</strong></td></tr>" +
                "<tr><td style='padding:10px;border:1px solid #ddd;'><strong>Citoyen:</strong></td>" +
                "<td style='padding:10px;border:1px solid #ddd;'>" + citizenName + "</td></tr>" +
                "<tr><td style='padding:10px;border:1px solid #ddd;'><strong>Description:</strong></td>" +
                "<td style='padding:10px;border:1px solid #ddd;'>" + description + "</td></tr>" +
                "</table>" +
                "<p style='color:#ff6b6b;'><strong>Action requise:</strong> Veuillez examiner cette réclamation et fournir une solution.</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }

    /**
     * Template pour notification Développeur
     */
    private String buildDeveloperNotificationTemplate(String claimId, String citizenName, String category, String level) {
        return "<!DOCTYPE html>" +
                "<html><head><meta charset='UTF-8'><style>body{font-family:Arial,sans-serif;}</style></head>" +
                "<body>" +
                "<div style='max-width:600px;margin:0 auto;padding:20px;border:2px solid #ff0000;border-radius:5px;background:#fff3cd;'>" +
                "<h2 style='color:#ff0000;'>🔴 ESCALADE TECHNIQUE REQUISE</h2>" +
                "<p>Une réclamation nécessite votre intervention technique.</p>" +
                "<table style='width:100%;border-collapse:collapse;background:white;'>" +
                "<tr><td style='padding:10px;border:1px solid #ddd;'><strong>ID Réclamation:</strong></td>" +
                "<td style='padding:10px;border:1px solid #ddd;'><strong>" + claimId + "</strong></td></tr>" +
                "<tr><td style='padding:10px;border:1px solid #ddd;'><strong>Citoyen:</strong></td>" +
                "<td style='padding:10px;border:1px solid #ddd;'>" + citizenName + "</td></tr>" +
                "<tr><td style='padding:10px;border:1px solid #ddd;'><strong>Catégorie:</strong></td>" +
                "<td style='padding:10px;border:1px solid #ddd;'>" + category + "</td></tr>" +
                "<tr><td style='padding:10px;border:1px solid #ddd;'><strong>Niveau:</strong></td>" +
                "<td style='padding:10px;border:1px solid #ddd;'><strong style='color:red;'>" + level + "</strong></td></tr>" +
                "</table>" +
                "<p style='color:#ff0000;'><strong>⚡ Priorité: Immédiate</strong></p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
}
