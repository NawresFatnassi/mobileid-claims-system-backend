package com.mobileid.controller;

import com.mobileid.document.Claim;
import com.mobileid.dto.AssignN2Request;
import com.mobileid.dto.ClaimCommentDto;
import com.mobileid.dto.ClaimResponse;
import com.mobileid.dto.ReplyRequest;
import com.mobileid.repository.ClaimRepository;
import com.mobileid.security.KeycloakTokenUtils;
import com.mobileid.service.AuditService;
import com.mobileid.service.ClaimService;
import com.mobileid.service.EmailService;
import com.mobileid.service.ClaimEventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for N2 (Manager/Responsable) operations
 * Handles claim assignment, responses to citizens, and escalations
 */
@RestController
@RequestMapping("/api/n2")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
@Slf4j
public class N2Controller {

    @Autowired
    private ClaimService claimService;

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private KeycloakTokenUtils keycloakTokenUtils;

    @Autowired
    private EmailService emailService;

    @Autowired
    private AuditService auditService;

    @Autowired
    private ClaimEventPublisher claimEventPublisher;

    /**
     * Vérifier si l'utilisateur est N2/Manager
     */
    private boolean isN2() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> {
                    String lowerRole = role.toLowerCase().trim();
                    return lowerRole.contains("n2") || lowerRole.contains("manager") || lowerRole.contains("responsable");
                });
    }

    /**
     * GET /api/n2/claims
     * Récupérer toutes les réclamations assignées au N2 courant
     */
    @GetMapping("/claims")
    public ResponseEntity<ClaimResponse> getAssignedClaims(@RequestParam(required = false) String status) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info("Principal: {}", auth != null ? auth.getPrincipal() : "null");
        log.info("Authorities: {}", auth != null ? auth.getAuthorities() : "null");

        try {
            String n2Email = keycloakTokenUtils.getEmail();
            
            log.info("📥 GET /api/n2/claims - Fetching assigned claims for N2: {}", n2Email);
            
            // Récupérer toutes les réclamations assignées à ce N2
            List<Claim> claims = claimRepository.findAll().stream()
                    .filter(c -> n2Email != null && n2Email.equals(c.getAssignedTo()))
                    .collect(Collectors.toList());
            
            // Filtrer par statut si fourni
            if (status != null && !status.isEmpty()) {
                claims = claims.stream()
                        .filter(c -> c.getStatus().getDisplayName().equalsIgnoreCase(status))
                        .collect(Collectors.toList());
            }
            
            log.info("✅ Found {} claims assigned to N2 {}", claims.size(), n2Email);
            return ResponseEntity.ok(new ClaimResponse(true, "Réclamations assignées", claims));
        } catch (Exception e) {
            log.error("❌ Erreur lors de la récupération des réclamations: {}", e.getMessage());
            return ResponseEntity.status(500).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    /**
     * GET /api/n2/claims/{id}
     * Récupérer les détails d'une réclamation spécifique
     */
    @GetMapping("/claims/{id}")
    public ResponseEntity<ClaimResponse> getClaimDetail(@PathVariable String id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info("Principal: {}", auth != null ? auth.getPrincipal() : "null");
        log.info("Authorities: {}", auth != null ? auth.getAuthorities() : "null");

        try {
            Claim claim = claimRepository.findById(id).orElse(null);
            if (claim == null) {
                log.warn("⚠️ Claim not found: {}", id);
                return ResponseEntity.status(404).body(new ClaimResponse(false, "Réclamation non trouvée"));
            }
            
            // Vérifier que le N2 est assigné à cette réclamation
            String n2Email = keycloakTokenUtils.getEmail();
            if (!n2Email.equals(claim.getAssignedTo())) {
                log.warn("❌ N2 {} trying to access unauthorized claim {}", n2Email, id);
                return ResponseEntity.status(403).body(new ClaimResponse(false, "Accès refusé"));
            }
            
            // Récupérer l'historique d'audit
            List<com.mobileid.document.AuditLog> auditHistory = auditService.getClaimAuditHistory(id);
            
            log.info("✅ Claim detail retrieved: {}", id);
            return ResponseEntity.ok(new ClaimResponse(true, "Détails de la réclamation", claim));
        } catch (Exception e) {
            log.error("❌ Erreur: {}", e.getMessage());
            return ResponseEntity.status(500).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    /**
     * POST /api/n2/claims/{id}/reply
     * Répondre à un citoyen (N2 envoie une réponse)
     */
    @PostMapping("/claims/{id}/reply")
    public ResponseEntity<ClaimResponse> replyCitizen(@PathVariable String id, @RequestBody ReplyRequest replyRequest) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info("Principal: {}", auth != null ? auth.getPrincipal() : "null");
        log.info("Authorities: {}", auth != null ? auth.getAuthorities() : "null");

        try {
            String n2Email = keycloakTokenUtils.getEmail();
            
            log.info("📧 POST /api/n2/claims/{}/reply - N2: {}", id, n2Email);
            
            Claim claim = claimRepository.findById(id).orElse(null);
            if (claim == null) {
                return ResponseEntity.status(404).body(new ClaimResponse(false, "Réclamation non trouvée"));
            }
            
            // Vérifier l'accès
            if (!n2Email.equals(claim.getAssignedTo())) {
                log.warn("❌ Unauthorized N2 access: {}", n2Email);
                return ResponseEntity.status(403).body(new ClaimResponse(false, "Accès refusé"));
            }
            
            // Mettre à jour la réponse et le statut
            claim.setResolution(replyRequest.getResponse());
            if (replyRequest.getStatus() != null) {
                claim.setStatus(com.mobileid.enums.ClaimStatus.fromDisplayName(replyRequest.getStatus()));
            }
            
            Claim updatedClaim = claimRepository.save(claim);
            
            // Envoyer email au citoyen
            emailService.sendClaimResponse(claim.getEmail(), claim.getCitizen(), id, replyRequest.getResponse());
            
            // Enregistrer l'audit
            auditService.logAction(id, AuditService.AuditActions.REPLY_SENT, 
                    AuditService.AuditSources.USER_ACTION, n2Email, 
                    "Réponse envoyée au citoyen: " + replyRequest.getResponse().substring(0, Math.min(50, replyRequest.getResponse().length())));
            
            log.info("✅ Réponse envoyée au citoyen pour la réclamation: {}", id);
            return ResponseEntity.ok(new ClaimResponse(true, "Réponse envoyée au citoyen", updatedClaim));
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'envoi de la réponse: {}", e.getMessage());
            return ResponseEntity.status(400).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    /**
     * PATCH /api/n2/claims/{id}/assign-developer
     * Assigner une réclamation à un développeur (escalade technique)
     */
    @PatchMapping("/claims/{id}/assign-developer")
    public ResponseEntity<ClaimResponse> assignToDeveloper(@PathVariable String id, @RequestBody AssignN2Request request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info("Principal: {}", auth != null ? auth.getPrincipal() : "null");
        log.info("Authorities: {}", auth != null ? auth.getAuthorities() : "null");

        try {
            String n2Email = keycloakTokenUtils.getEmail();
            
            log.info("🔨 PATCH /api/n2/claims/{}/assign-developer - Dev: {}", id, request.getN2Email());
            
            Claim claim = claimRepository.findById(id).orElse(null);
            if (claim == null) {
                return ResponseEntity.status(404).body(new ClaimResponse(false, "Réclamation non trouvée"));
            }
            
            // Vérifier l'accès
            if (!n2Email.equals(claim.getAssignedTo())) {
                return ResponseEntity.status(403).body(new ClaimResponse(false, "Accès refusé"));
            }
            
            String previousDeveloper = claim.getAssignedDeveloper();
            claim.setAssignedDeveloper(request.getN2Email());
            claim.setStatus(com.mobileid.enums.ClaimStatus.EN_COURS);
            
            Claim updatedClaim = claimRepository.save(claim);
            
            // Notifier le développeur
            emailService.notifyDeveloperAssignment(request.getN2Email(), id, claim.getCitizen(), 
                    claim.getCategory().getDisplayName(), claim.getLevel().getDisplayName());
            
            // Audit
            auditService.logActionWithChanges(id, AuditService.AuditActions.ASSIGNED_TO_DEVELOPER,
                    AuditService.AuditSources.USER_ACTION, n2Email,
                    "Escalade technique", previousDeveloper, request.getN2Email());
            
            log.info("✅ Réclamation escaladée au développeur: {}", request.getN2Email());
            return ResponseEntity.ok(new ClaimResponse(true, "Assignée au développeur", updatedClaim));
        } catch (Exception e) {
            log.error("❌ Erreur: {}", e.getMessage());
            return ResponseEntity.status(400).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    /**
     * PATCH /api/n2/claims/{id}/status
     * Mettre à jour le statut d'une réclamation
     */
    @PatchMapping("/claims/{id}/status")
    public ResponseEntity<ClaimResponse> updateClaimStatus(@PathVariable String id, 
                                                          @RequestBody com.mobileid.dto.StatusUpdateRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info("Principal: {}", auth != null ? auth.getPrincipal() : "null");
        log.info("Authorities: {}", auth != null ? auth.getAuthorities() : "null");

        try {
            String n2Email = keycloakTokenUtils.getEmail();
            
            log.info("📊 PATCH /api/n2/claims/{}/status - New status: {}", id, request.getStatus());
            
            Claim claim = claimRepository.findById(id).orElse(null);
            if (claim == null) {
                return ResponseEntity.status(404).body(new ClaimResponse(false, "Réclamation non trouvée"));
            }
            
            if (!n2Email.equals(claim.getAssignedTo())) {
                return ResponseEntity.status(403).body(new ClaimResponse(false, "Accès refusé"));
            }
            
            String previousStatus = claim.getStatus().getDisplayName();
            claim.setStatus(com.mobileid.enums.ClaimStatus.fromDisplayName(request.getStatus()));
            
            Claim updatedClaim = claimRepository.save(claim);
            
            auditService.logActionWithChanges(id, AuditService.AuditActions.STATUS_CHANGED,
                    AuditService.AuditSources.USER_ACTION, n2Email,
                    "Changement de statut", previousStatus, request.getStatus());
            
            log.info("✅ Statut mis à jour: {} -> {}", previousStatus, request.getStatus());
            return ResponseEntity.ok(new ClaimResponse(true, "Statut mis à jour", updatedClaim));
        } catch (Exception e) {
            log.error("❌ Erreur: {}", e.getMessage());
            return ResponseEntity.status(400).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    /**
     * POST /api/n2/claims/{id}/comment
     * Ajouter un commentaire interne
     */
    @PostMapping("/claims/{id}/comment")
    public ResponseEntity<ClaimResponse> addInternalComment(@PathVariable String id, @RequestBody ClaimCommentDto comment) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info("Principal: {}", auth != null ? auth.getPrincipal() : "null");
        log.info("Authorities: {}", auth != null ? auth.getAuthorities() : "null");

        try {
            String n2Email = keycloakTokenUtils.getEmail();
            
            log.info("💬 POST /api/n2/claims/{}/comment - N2: {}", id, n2Email);
            
            comment.setAuthor(n2Email);
            comment.setAuthorRole("N2");
            
            Claim claim = claimService.addComment(id, comment);
            
            auditService.logAction(id, AuditService.AuditActions.COMMENT_ADDED,
                    AuditService.AuditSources.USER_ACTION, n2Email,
                    "Commentaire interne: " + comment.getMessage().substring(0, Math.min(50, comment.getMessage().length())));
            
            return ResponseEntity.ok(new ClaimResponse(true, "Commentaire ajouté", claim));
        } catch (Exception e) {
            log.error("❌ Erreur: {}", e.getMessage());
            return ResponseEntity.status(400).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    /**
     * POST /api/n2/claims/{id}/return-to-operator
     * Retourner une réclamation à l'opérateur avec résolution
     */
    @PostMapping("/claims/{id}/return-to-operator")
    public ResponseEntity<ClaimResponse> returnToOperator(@PathVariable String id, @RequestBody ReplyRequest replyRequest) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info("Principal: {}", auth != null ? auth.getPrincipal() : "null");
        log.info("Authorities: {}", auth != null ? auth.getAuthorities() : "null");

        try {
            String n2Email = keycloakTokenUtils.getEmail();
            Claim claim = claimRepository.findById(id).orElse(null);
            if (claim == null) {
                return ResponseEntity.status(404).body(new ClaimResponse(false, "Réclamation non trouvée"));
            }
            if (!n2Email.equals(claim.getAssignedTo())) {
                return ResponseEntity.status(403).body(new ClaimResponse(false, "Accès refusé"));
            }
            // Mettre à jour la résolution et le statut
            claim.setResolution(replyRequest.getResponse());
            if (replyRequest.getStatus() != null) {
                claim.setStatus(com.mobileid.enums.ClaimStatus.fromDisplayName(replyRequest.getStatus()));
            }
            claim.setAssignedTo(claim.getOperatorEmail()); // Retour à l'opérateur
            Claim updatedClaim = claimRepository.save(claim);
            // Publier l'événement WebSocket pour notification opérateur
            claimEventPublisher.publishReturnToOperator(updatedClaim, n2Email);
            // Audit
            auditService.logAction(id, AuditService.AuditActions.RETURNED_TO_OPERATOR,
                    AuditService.AuditSources.USER_ACTION, n2Email,
                    "Réclamation retournée à l'opérateur avec résolution: " + replyRequest.getResponse());
            return ResponseEntity.ok(new ClaimResponse(true, "Réclamation retournée à l'opérateur", updatedClaim));
        } catch (Exception e) {
            log.error("❌ Erreur lors du retour à l'opérateur: {}", e.getMessage());
            return ResponseEntity.status(400).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }
}
