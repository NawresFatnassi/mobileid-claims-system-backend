package com.mobileid.service;

import com.mobileid.document.Claim;
import com.mobileid.enums.ClaimStatus;
import com.mobileid.enums.Priority;
import com.mobileid.enums.ClaimCategory;
import com.mobileid.repository.ClaimRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import javax.mail.*;
import javax.mail.internet.MimeBodyPart;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service pour écouter les emails Gmail et créer automatiquement les claims
 * Se connecte via IMAP toutes les 5 minutes
 */
@Service
@ConditionalOnProperty(prefix = "gmail", name = "enabled", havingValue = "true")
@Slf4j
public class GmailEmailListenerService {

    @Autowired
    private ClaimRepository claimRepository;

    // Configuration Gmail (à mettre dans application.yml)
    @Value("${gmail.email:}")
    private String gmailEmail;

    @Value("${gmail.password:}")
    private String gmailPassword;

    private Set<String> processedMessageIds = Collections.synchronizedSet(new HashSet<>());

    /**
     * Scheduled task - Check Gmail every 5 minutes
     * Exécuté automatiquement par Spring Boot au démarrage
     */
    @Scheduled(fixedDelay = 300000) // 5 minutes = 300000 ms
    public void checkGmailForNewClaims() {
        try {
            log.info("📧 Starting Gmail check...");
            
            // Connexion à Gmail IMAP
            Session session = createGmailSession();
            Store store = session.getStore("imaps");
            store.connect("imap.gmail.com", gmailEmail, gmailPassword);
            
            // Ouvrir la boîte de réception
            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);
            
            log.info("📧 Connected to Gmail - Total messages: {}", inbox.getMessageCount());
            
            // Récupérer les 20 derniers messages
            Message[] messages = inbox.getMessages(Math.max(1, inbox.getMessageCount() - 20), inbox.getMessageCount());
            
            int claimsCreated = 0;
            
            for (Message message : messages) {
                try {
                    String messageId = message.getHeader("Message-ID")[0];
                    
                    // Vérifier si on a déjà traité ce message
                    if (processedMessageIds.contains(messageId)) {
                        log.debug("⏭️  Message déjà traité: {}", messageId);
                        continue;
                    }
                    
                    // Parser le message et créer un claim
                    if (parseAndCreateClaim(message)) {
                        processedMessageIds.add(messageId);
                        claimsCreated++;
                        
                        // Marquer le message comme lu dans Gmail
                        message.setFlag(Flags.Flag.SEEN, true);
                    }
                } catch (Exception e) {
                    log.error("❌ Erreur lors du traitement du message: {}", e.getMessage());
                }
            }
            
            inbox.close(false);
            store.close();
            
            log.info("✅ Gmail check completed - {} new claims created", claimsCreated);
            
        } catch (Exception e) {
            log.error("❌ Erreur lors de la vérification de Gmail: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Parser le contenu de l'email et créer un claim
     * Format attendu:
     * Nom: Dupont
     * Prénom: Marie
     * CIN: 12345678
     * Message: Contenu de la réclamation...
     */
    private boolean parseAndCreateClaim(Message message) throws MessagingException, IOException {
        try {
            String subject = message.getSubject();
            String content = getEmailContent(message);
            String fromEmail = message.getFrom()[0].toString();
            
            log.info("📧 Processing email from: {} - Subject: {}", fromEmail, subject);
            log.debug("   Content: {}", content);
            
            // Parser le contenu
            String nom = extractField(content, "Nom");
            String prenom = extractField(content, "Prénom");
            String cin = extractField(content, "CIN");
            String messageContent = extractField(content, "Message");
            
            // Validation basique
            if (nom == null || prenom == null) {
                log.warn("⚠️  Email invalide - Nom ou Prénom manquant");
                return false;
            }
            
            // Créer le claim
            Claim claim = new Claim();
            claim.setCitizen(prenom + " " + nom);
            claim.setEmail(fromEmail);
            claim.setCin(cin != null ? cin : "");
            claim.setPhone("");
            claim.setDescription(messageContent != null ? messageContent : "Réclamation reçue via email");
            
            // Important: Marquer comme non-lue
            claim.setRead(false);
            
            // Assigner à l'opérateur par défaut (peut être configuré)
            claim.setOperatorEmail("operator4@example.com"); // Opérateur par défaut
            
            // Autres champs par défaut
            claim.setStatus(ClaimStatus.EN_ATTENTE);           // ✅ Enum
            claim.setPriority(Priority.MOYENNE);               // ✅ Enum
            claim.setCategory(ClaimCategory.PROBLEME_TECHNIQUE);  // ✅ Enum fixe
            claim.setCreatedAt(LocalDateTime.now());
            claim.setUpdatedAt(LocalDateTime.now());
            
            // Sauvegarder
            Claim savedClaim = claimRepository.save(claim);
            
            log.info("✅ Claim créé depuis email - ID: {}", savedClaim.getId());
            log.info("   Citizen: {} {} - Email: {}", prenom, nom, fromEmail);
            log.info("   CIN: {} - Status: {}", cin, savedClaim.getStatus());
            
            return true;
            
        } catch (MessagingException e) {
            log.error("❌ Erreur message: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Extraire un champ du contenu de l'email
     * Exemple: "Nom: Dupont" → retourne "Dupont"
     */
    private String extractField(String content, String fieldName) {
        if (content == null) return null;
        
        Pattern pattern = Pattern.compile(fieldName + "\\s*:\\s*(.+?)(?=\\n|$)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(content);
        
        if (matcher.find()) {
            String value = matcher.group(1).trim();
            log.debug("   {} extrait: {}", fieldName, value);
            return value.isEmpty() ? null : value;
        }
        
        return null;
    }

    /**
     * Récupérer le contenu texte de l'email
     */
    private String getEmailContent(Message message) throws MessagingException, IOException {
        try {
            // Essayer d'obtenir le texte
            if (message.isMimeType("text/plain")) {
                return (String) message.getContent();
            }
            
            // Si c'est multipart
            if (message.isMimeType("multipart/*")) {
                Multipart mp = (Multipart) message.getContent();
                for (int i = 0; i < mp.getCount(); i++) {
                    MimeBodyPart part = (MimeBodyPart) mp.getBodyPart(i);
                    
                    if (part.isMimeType("text/plain")) {
                        return (String) part.getContent();
                    }
                    
                    if (part.isMimeType("text/html")) {
                        // Convertir HTML en texte simple
                        String html = (String) part.getContent();
                        return html.replaceAll("<[^>]*>", "").trim();
                    }
                }
            }
        } catch (Exception e) {
            log.error("Erreur extraction contenu: {}", e.getMessage());
        }
        
        return message.getContentType();
    }

    /**
     * Créer une session IMAP sécurisée pour Gmail
     */
    private Session createGmailSession() {
        Properties props = new Properties();
        props.put("mail.imap.host", "imap.gmail.com");
        props.put("mail.imap.port", "993");
        props.put("mail.imap.starttls.enable", "true");
        props.put("mail.imap.starttls.required", "true");
        props.put("mail.imap.ssl.enable", "true");
        props.put("mail.imap.ssl.protocols", "TLSv1.2");
        props.put("mail.debug", "false");
        
        return Session.getInstance(props);
    }
}
