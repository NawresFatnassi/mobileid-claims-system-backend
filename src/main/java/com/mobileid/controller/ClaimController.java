package com.mobileid.controller;

import com.mobileid.document.Claim;
import com.mobileid.dto.ClaimCommentDto;
import com.mobileid.dto.AssignN2Request;
import com.mobileid.dto.ClaimRequest;
import com.mobileid.dto.ClaimResponse;
import com.mobileid.dto.ReplyRequest;
import com.mobileid.dto.ReturnToOperatorRequest;
import com.mobileid.dto.StatusUpdateRequest;
import com.mobileid.enums.ClaimLevel;
import com.mobileid.enums.ClaimStatus;
import com.mobileid.repository.ClaimRepository;
import com.mobileid.security.KeycloakTokenUtils;
import com.mobileid.service.ClaimEventPublisher;
import com.mobileid.service.ClaimService;
import com.mobileid.service.AuditService;
import com.mobileid.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/claims")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
@Slf4j
public class ClaimController {

    @Autowired
    private ClaimService claimService;

    @Autowired
    private KeycloakTokenUtils keycloakTokenUtils;

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ClaimEventPublisher claimEventPublisher;

    @Autowired
    private AuditService auditService;

    /**
     * Vérifier si l'utilisateur a le rôle 'operator' (Opérateur BRC)
     */
    private boolean isOperator() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> {
                    String lowerRole = role.toLowerCase().trim();
                    return lowerRole.equals("operator") || lowerRole.equals("role_operator");
                });
    }

    /**
     * Vérifier si l'utilisateur a le rôle 'responsable_n2'
     */
    private boolean isResponsableN2() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> {
                    String lowerRole = role.toLowerCase().trim();
                    return lowerRole.contains("responsable") || lowerRole.equals("responsable_n2")
                            || lowerRole.equals("role_responsable_n2");
                });
    }

    @GetMapping
    public ResponseEntity<ClaimResponse> getAllClaims() {
        try {
            String role = keycloakTokenUtils.getRole();
            String email = keycloakTokenUtils.getEmail();
            
            log.info("📥 GET /api/claims - Fetching claims for user: {} (role: {})", email, role);
            
            List<Claim> claims = claimService.getAllClaims(role, email);
            
            log.info("✅ Found {} claims for user {}", claims.size(), email);
            if (claims.isEmpty()) {
                log.warn("⚠️ No claims found - might be a filtering issue");
            }
            
            return ResponseEntity.ok(new ClaimResponse(true, "Réclamations récupérées", claims));
        } catch (Exception e) {
            log.error("❌ Error fetching claims: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClaimResponse> getClaimById(@PathVariable String id) {
        try {
            Claim claim = claimService.getClaimById(id);
            return ResponseEntity.ok(new ClaimResponse(true, "Réclamation trouvée", claim));
        } catch (Exception e) {
            return ResponseEntity.status(404).body(new ClaimResponse(false, "Réclamation non trouvée"));
        }
    }

    @PostMapping
    public ResponseEntity<ClaimResponse> createClaim(@RequestBody ClaimRequest request) {
        try {
            log.info("📝 POST /api/claims - Starting claim creation...");
            
            // ✅ Vérifier que c'est un opérateur BRC
            if (!isOperator()) {
                log.warn("❌ Tentative de création de réclamation par un utilisateur non-opérateur");
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ClaimResponse(false, "Seuls les opérateurs BRC peuvent créer des réclamations"));
            }
            
            String operatorEmail = keycloakTokenUtils.getEmail();
            log.info("👤 Operator email: {}", operatorEmail);
            log.info("📋 Citizen email from form: {}", request.getEmail());
            
            // NE PAS écraser l'email du citoyen - le garder tel quel
            // request.setEmail(operatorEmail); // ❌ NON! Ceci écrase l'email du citoyen!
            
            // Assigner la réclamation à l'opérateur qui la crée
            request.setAssignedTo(operatorEmail);
            log.info("✅ Claim will be assigned to operator: {}", operatorEmail);
            
            log.info("💾 Saving claim to database...");
            Claim claim = claimService.createClaim(request);
            log.info("✅ Claim saved with ID: {}", claim.getId());
            
            // ✅ Assigner aux administrateurs aussi
            List<String> adminEmails = claimService.getAllAdminEmails();
            log.info("👨‍💼 Found {} admins to assign", adminEmails.size());
            
            claim.setOperatorEmail(operatorEmail);
            claim.setAssignedAdmins(adminEmails);
            claim = claimRepository.save(claim);

            log.info("✅ Réclamation créée par opérateur: {} (ID: {}) - Assignée à {} admins", 
                    operatorEmail, claim.getId(), adminEmails.size());

            if (claim.getEmail() != null && !claim.getEmail().isBlank()) {
                emailService.sendClaimConfirmation(
                        claim.getEmail(),
                        claim.getCitizen(),
                        claim.getId(),
                        claim.getDescription()
                );
            }
                String role = keycloakTokenUtils.getRole();
                String description = "Claim created; assignedTo=" + claim.getAssignedTo()
                    + "; category=" + (claim.getCategory() != null ? claim.getCategory().getDisplayName() : "")
                    + "; status=" + (claim.getStatus() != null ? claim.getStatus().name() : "");
                auditService.logAction(claim.getId(), AuditService.AuditActions.CLAIM_CREATED,
                    AuditService.AuditSources.API, operatorEmail, role, description);
            claimEventPublisher.publish("CLAIM_CREATED", claim);
            return ResponseEntity.status(201).body(new ClaimResponse(true, "Réclamation créée", claim));
        } catch (Exception e) {
            log.error("❌ Erreur lors de la création de réclamation: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(400).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClaimResponse> updateClaim(@PathVariable String id, @RequestBody ClaimRequest request) {
        try {
            String email = keycloakTokenUtils.getEmail();
            log.info("🔄 Mise à jour de réclamation {} par: {}", id, email);
            
            Claim claim = claimService.updateClaim(id, request);
            log.info("✅ Réclamation {} mise à jour avec succès", id);
                String role = keycloakTokenUtils.getRole();
                auditService.logAction(claim.getId(), AuditService.AuditActions.CLAIM_UPDATED,
                    AuditService.AuditSources.API, email, role, "Claim updated");
            claimEventPublisher.publish("CLAIM_UPDATED", claim);
            return ResponseEntity.ok(new ClaimResponse(true, "Réclamation mise à jour", claim));
        } catch (Exception e) {
            log.error("❌ Erreur lors de la mise à jour de la réclamation {}: {}", id, e.getMessage());
            return ResponseEntity.status(400).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ClaimResponse> deleteClaim(@PathVariable String id) {
        try {
            if (!isOperator()) {
                log.warn("❌ Tentative de suppression de réclamation par un utilisateur non-opérateur");
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ClaimResponse(false, "Seuls les opérateurs BRC peuvent supprimer leurs réclamations"));
            }
            
            String email = keycloakTokenUtils.getEmail();
            log.info("🗑️ Suppression de réclamation {} demandée par: {}", id, email);

            Claim claim = claimRepository.findById(id).orElse(null);
            if (claim == null) {
                return ResponseEntity.status(404).body(new ClaimResponse(false, "Réclamation non trouvée"));
            }

            String role = keycloakTokenUtils.getRole();
            auditService.logAction(claim.getId(), AuditService.AuditActions.CLAIM_DELETED,
                    AuditService.AuditSources.API, email, role, "Claim deleted");
            claimService.deleteClaim(id);
            claimEventPublisher.publish("CLAIM_DELETED", claim);
            log.info("✅ Réclamation {} supprimée avec succès", id);
            return ResponseEntity.ok(new ClaimResponse(true, "Réclamation supprimée", claim));
        } catch (Exception e) {
            log.error("❌ Erreur lors de la suppression de la réclamation {}: {}", id, e.getMessage());
            return ResponseEntity.status(404).body(new ClaimResponse(false, "Réclamation non trouvée"));
        }
    }

    @PostMapping("/{id}/comment")
    public ResponseEntity<ClaimResponse> addComment(@PathVariable String id, @RequestBody ClaimCommentDto comment) {
        try {
            String email = keycloakTokenUtils.getEmail();
            comment.setAuthor(email);
            
            log.info("💬 Commentaire ajouté à la réclamation {} par: {}", id, email);
            Claim claim = claimService.addComment(id, comment);
            log.info("✅ Commentaire ajouté avec succès à la réclamation {}", id);
                String role = keycloakTokenUtils.getRole();
                auditService.logAction(claim.getId(), AuditService.AuditActions.COMMENT_ADDED,
                    AuditService.AuditSources.API, email, role, comment.getMessage());
            claimEventPublisher.publish("CLAIM_COMMENT_ADDED", claim);
            return ResponseEntity.ok(new ClaimResponse(true, "Commentaire ajouté", claim));
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'ajout de commentaire à la réclamation {}: {}", id, e.getMessage());
            return ResponseEntity.status(400).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ClaimResponse> updateStatus(@PathVariable String id, @RequestBody StatusUpdateRequest request) {
        try {
            String email = keycloakTokenUtils.getEmail();
            log.info("📊 Mise à jour du statut de la réclamation {} vers: {} (par: {})", id, request.getStatus(), email);
            Claim existing = claimRepository.findById(id).orElse(null);
            if (existing == null) {
                return ResponseEntity.status(404).body(new ClaimResponse(false, "Réclamation non trouvée"));
            }

            String previousStatus = existing.getStatus() != null ? existing.getStatus().name() : null;
            Claim claim = claimService.updateStatus(id, request.getStatus());
            log.info("✅ Statut de la réclamation {} mis à jour avec succès", id);
            String role = keycloakTokenUtils.getRole();
            auditService.logActionWithChanges(claim.getId(), AuditService.AuditActions.STATUS_CHANGED,
                    AuditService.AuditSources.API, email, role,
                    "Status updated", previousStatus, request.getStatus());
            claimEventPublisher.publish("CLAIM_STATUS_UPDATED", claim);
            return ResponseEntity.ok(new ClaimResponse(true, "Statut mis à jour", claim));
        } catch (Exception e) {
            log.error("❌ Erreur lors de la mise à jour du statut de la réclamation {}: {}", id, e.getMessage());
            return ResponseEntity.status(400).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    /**
     * PATCH /api/claims/{id}/assign-n2
     * Assigner une reclamation a un responsable N2
     */
    @PatchMapping("/{id}/assign-n2")
    public ResponseEntity<ClaimResponse> assignToN2(@PathVariable String id, @RequestBody AssignN2Request request) {
        try {
            if (!isOperator()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ClaimResponse(false, "Seuls les operateurs peuvent assigner"));
            }

            String operatorEmail = keycloakTokenUtils.getEmail();

            Claim claim = claimRepository.findById(id).orElse(null);
            if (claim == null) {
                return ResponseEntity.status(404).body(new ClaimResponse(false, "Reclamation non trouvee"));
            }

            if (claim.getOperatorEmail() == null || !claim.getOperatorEmail().equals(operatorEmail)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ClaimResponse(false, "Seul l'operateur createur peut assigner"));
            }

            if (request.getN2Email() == null || request.getN2Email().isBlank()) {
                return ResponseEntity.status(400).body(new ClaimResponse(false, "Email du responsable N2 requis"));
            }
            String previousAssignedTo = claim.getAssignedTo();
            String previousStatus = claim.getStatus() != null ? claim.getStatus().name() : null;
            claim.setAssignedTo(request.getN2Email());
            claim.setStatus(ClaimStatus.EN_ATTENTE_N2);
            claim.setLevel(ClaimLevel.LEVEL_2);
            claim.setRead(false);
            Claim updatedClaim = claimRepository.save(claim);

            emailService.notifyN2Assignment(
                    request.getN2Email(),
                    updatedClaim.getId(),
                    updatedClaim.getCitizen(),
                    updatedClaim.getDescription()
            );

                String role = keycloakTokenUtils.getRole();
                String newValue = "assignedTo=" + request.getN2Email() + "; status=" + ClaimStatus.EN_ATTENTE_N2.name();
                String prevValue = "assignedTo=" + (previousAssignedTo != null ? previousAssignedTo : "")
                    + "; status=" + (previousStatus != null ? previousStatus : "");
                auditService.logActionWithChanges(updatedClaim.getId(), AuditService.AuditActions.ASSIGNED_TO_N2,
                    AuditService.AuditSources.API, operatorEmail, role,
                    "Assigned to N2", prevValue, newValue);
                claimEventPublisher.publish("CLAIM_ASSIGNED_N2", updatedClaim);
            return ResponseEntity.ok(new ClaimResponse(true, "Reclamation assignee au N2", updatedClaim));
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'assignation N2: {}", e.getMessage());
            return ResponseEntity.status(400).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    /**
     * PATCH /api/claims/{id}/return-to-operator
     * Le responsable N2 envoie la resolution a l'operateur pour reponse citoyen
     */
    @PatchMapping("/{id}/return-to-operator")
    public ResponseEntity<ClaimResponse> returnToOperator(@PathVariable String id,
                                                          @RequestBody ReturnToOperatorRequest request) {
        try {
            if (!isResponsableN2()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ClaimResponse(false, "Seuls les responsables N2 peuvent retourner"));
            }

            String n2Email = keycloakTokenUtils.getEmail();
            Claim claim = claimRepository.findById(id).orElse(null);
            if (claim == null) {
                return ResponseEntity.status(404).body(new ClaimResponse(false, "Reclamation non trouvee"));
            }

            if (n2Email == null || !n2Email.equals(claim.getAssignedTo())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ClaimResponse(false, "Acces refuse"));
            }

            if (request.getResolution() == null || request.getResolution().isBlank()) {
                return ResponseEntity.status(400).body(new ClaimResponse(false, "Resolution requise"));
            }
            String previousAssignedTo = claim.getAssignedTo();
            String previousStatus = claim.getStatus() != null ? claim.getStatus().name() : null;
            String previousResolution = claim.getResolution();
            claim.setResolution(request.getResolution());
            claim.setStatus(ClaimStatus.A_REPONDRE_N1);
            claim.setRead(false);

            if (claim.getOperatorEmail() != null && !claim.getOperatorEmail().isBlank()) {
                claim.setAssignedTo(claim.getOperatorEmail());
            }

            Claim updatedClaim = claimRepository.save(claim);
                String role = keycloakTokenUtils.getRole();
                String prevValue = "assignedTo=" + (previousAssignedTo != null ? previousAssignedTo : "")
                    + "; status=" + (previousStatus != null ? previousStatus : "")
                    + "; resolution=" + (previousResolution != null ? previousResolution : "");
                String newValue = "assignedTo=" + (updatedClaim.getAssignedTo() != null ? updatedClaim.getAssignedTo() : "")
                    + "; status=" + ClaimStatus.A_REPONDRE_N1.name()
                    + "; resolution=" + request.getResolution();
                auditService.logActionWithChanges(updatedClaim.getId(), AuditService.AuditActions.RETURNED_TO_OPERATOR,
                    AuditService.AuditSources.API, n2Email, role,
                    "Returned to operator", prevValue, newValue);
            claimEventPublisher.publishReturnToOperator(updatedClaim, n2Email);
            return ResponseEntity.ok(new ClaimResponse(true, "Reclamation retournee a l'operateur", updatedClaim));
        } catch (Exception e) {
            log.error("❌ Erreur lors du retour a l'operateur: {}", e.getMessage());
            return ResponseEntity.status(400).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    /**
     * POST /api/claims/{id}/reply
     * Permet a l'operateur de repondre a une reclamation et notifier le citoyen
     */
    @PostMapping("/{id}/reply")
    public ResponseEntity<ClaimResponse> replyClaim(@PathVariable String id, @RequestBody ReplyRequest request) {
        try {
            if (!isOperator()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ClaimResponse(false, "Seuls les operateurs peuvent repondre"));
            }

            String operatorEmail = keycloakTokenUtils.getEmail();
            Claim claim = claimRepository.findById(id).orElse(null);
            if (claim == null) {
                return ResponseEntity.status(404).body(new ClaimResponse(false, "Reclamation non trouvee"));
            }

            boolean canAccess = operatorEmail != null
                    && (operatorEmail.equals(claim.getAssignedTo()) || operatorEmail.equals(claim.getOperatorEmail()));
            if (!canAccess) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ClaimResponse(false, "Acces refuse"));
            }
            String previousResolution = claim.getResolution();
            String previousStatus = claim.getStatus() != null ? claim.getStatus().name() : null;
            claim.setResolution(request.getResponse());
            if (request.getStatus() != null && !request.getStatus().isBlank()) {
                claim.setStatus(ClaimStatus.fromDisplayName(request.getStatus()));
            } else {
                claim.setStatus(ClaimStatus.RESOLU);
            }
            claim.setRead(true);

            Claim updatedClaim = claimRepository.save(claim);

            if (claim.getEmail() != null && !claim.getEmail().isBlank()) {
                emailService.sendClaimResponse(
                        claim.getEmail(),
                        claim.getCitizen(),
                        claim.getId(),
                        request.getResponse()
                );
            }
                String role = keycloakTokenUtils.getRole();
                String prevValue = "status=" + (previousStatus != null ? previousStatus : "")
                    + "; resolution=" + (previousResolution != null ? previousResolution : "");
                String newValue = "status=" + (updatedClaim.getStatus() != null ? updatedClaim.getStatus().name() : "")
                    + "; resolution=" + request.getResponse();
                auditService.logActionWithChanges(updatedClaim.getId(), AuditService.AuditActions.REPLY_SENT,
                    AuditService.AuditSources.API, operatorEmail, role,
                    "Reply sent to citizen", prevValue, newValue);
            claimEventPublisher.publish("CLAIM_REPLIED", updatedClaim);
            return ResponseEntity.ok(new ClaimResponse(true, "Reponse envoyee", updatedClaim));
        } catch (Exception e) {
            log.error("❌ Erreur lors de la reponse: {}", e.getMessage());
            return ResponseEntity.status(400).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<ClaimResponse> getStatistics() {
        try {
            String role = keycloakTokenUtils.getRole();
            String email = keycloakTokenUtils.getEmail();
            Map<String, Integer> stats = claimService.getStatistics(role, email);
            return ResponseEntity.ok(new ClaimResponse(true, "Statistiques récupérées", stats));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    /**
     * POST /api/claims/from-email
     * Créer une réclamation À PARTIR d'un email externe
     * Le citoyen envoie un email avec nom, prénom, email, CIN
     * Système crée automatiquement la réclamation et la marque non-lue
     */
    @PostMapping("/from-email")
    public ResponseEntity<ClaimResponse> createClaimFromEmail(@RequestBody com.mobileid.dto.EmailClaimRequest emailClaim) {
        try {
            String operatorEmail = keycloakTokenUtils.getEmail();
            
            log.info("📧 POST /api/claims/from-email - Créating claim from external email");
            log.info("   Source email: {}", emailClaim.getFromEmail());
            log.info("   Citizen: {} {}", emailClaim.getPrenom(), emailClaim.getNom());
            log.info("   Email: {}", emailClaim.getEmail());
            log.info("   CIN: {}", emailClaim.getCin());
            log.info("   Received by operator: {}", operatorEmail);

            // Créer une nouvelle réclamation
            Claim claim = new Claim();
            claim.setCitizen(emailClaim.getPrenom() + " " + emailClaim.getNom());
            claim.setEmail(emailClaim.getEmail());
            claim.setCin(emailClaim.getCin());
            claim.setPhone(""); // Non fourni dans l'email
            
            // Marquer comme non-lue (important!)
            claim.setRead(false);
            
            // ✅ IMPORTANT: Assigner à l'opérateur COURANT qui reçoit l'email
            claim.setOperatorEmail(operatorEmail);
            
            // Description par défaut (peut être améliorée)
            claim.setDescription("Réclamation reçue via email externe");
            
            // Sauvegarder
            Claim savedClaim = claimRepository.save(claim);

            log.info("✅ Réclamation créée depuis email avec succès - ID: {}", savedClaim.getId());
            log.info("   isRead: {}", savedClaim.isRead());
            log.info("   operatorEmail: {}", savedClaim.getOperatorEmail());

            if (savedClaim.getEmail() != null && !savedClaim.getEmail().isBlank()) {
                emailService.sendClaimConfirmation(
                        savedClaim.getEmail(),
                        savedClaim.getCitizen(),
                        savedClaim.getId(),
                        savedClaim.getDescription()
                );
            }
                String role = keycloakTokenUtils.getRole();
                auditService.logAction(savedClaim.getId(), AuditService.AuditActions.CLAIM_CREATED,
                    AuditService.AuditSources.EMAIL, operatorEmail, role,
                    "Claim created from email");
                claimEventPublisher.publish("CLAIM_CREATED_FROM_EMAIL", savedClaim);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ClaimResponse(true, "Réclamation créée depuis email", savedClaim));
        } catch (Exception e) {
            log.error("❌ Erreur lors de la création de la réclamation depuis email: {}", e.getMessage());
            return ResponseEntity.status(400)
                    .body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    /**
     * GET /api/claims/unread
     * Récupérer TOUTES les réclamations NON LUES de l'utilisateur courant (opérateur)
     * Badge du sidebar utilise cet endpoint pour afficher le compteur
     */
    @GetMapping("/unread")
    public ResponseEntity<ClaimResponse> getUnreadClaims() {
        try {
            String email = keycloakTokenUtils.getEmail();
            String role = keycloakTokenUtils.getRole();
            
            log.info("📖 GET /api/claims/unread - Fetching unread claims for: {} (role: {})", email, role);
            
            // Utiliser le service pour filtrer les claims non lues
            List<Claim> unreadClaims = claimService.getUnreadClaims(email, role);
            
            log.info("✅ Found {} unread claims for user {}", unreadClaims.size(), email);
            
            return ResponseEntity.ok(new ClaimResponse(true, "Réclamations non lues", unreadClaims));
        } catch (Exception e) {
            log.error("❌ Erreur lors de la récupération des réclamations non lues: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }

    /**
     * PATCH /api/claims/{id}/mark-read
     * Marquer une réclamation comme LUE
     * Appelée quand l'opérateur clique sur la notification
     */
    @PatchMapping("/{id}/mark-read")
    public ResponseEntity<ClaimResponse> markClaimAsRead(@PathVariable String id) {
        try {
            String email = keycloakTokenUtils.getEmail();
            
            log.info("✅ PATCH /api/claims/{}/mark-read - Marking as read for user: {}", id, email);
            
            Claim claim = claimRepository.findById(id).orElse(null);
            if (claim == null) {
                log.warn("⚠️ Claim not found: {}", id);
                return ResponseEntity.status(404)
                        .body(new ClaimResponse(false, "Réclamation non trouvée"));
            }
            
            // Marquer comme lue
            claim.setRead(true);
            Claim updatedClaim = claimRepository.save(claim);
            
            log.info("✅ Réclamation {} marquée comme lue", id);
                String role = keycloakTokenUtils.getRole();
                auditService.logAction(updatedClaim.getId(), AuditService.AuditActions.CLAIM_READ,
                    AuditService.AuditSources.API, email, role, "Claim marked as read");
            claimEventPublisher.publish("CLAIM_MARKED_READ", updatedClaim);
            
            return ResponseEntity.ok(new ClaimResponse(true, "Réclamation marquée comme lue", updatedClaim));
        } catch (Exception e) {
            log.error("❌ Erreur lors du marquage de la réclamation comme lue: {}", e.getMessage());
            return ResponseEntity.status(400)
                    .body(new ClaimResponse(false, "Erreur: " + e.getMessage()));
        }
    }
}
