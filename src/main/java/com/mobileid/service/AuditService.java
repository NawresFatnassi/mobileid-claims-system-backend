package com.mobileid.service;

import com.mobileid.document.AuditLog;
import com.mobileid.repository.AuditLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service d'audit
 * Enregistre toutes les actions effectuées sur les réclamations
 */
@Service
@Slf4j
public class AuditService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    /**
     * Enregistrer une action d'audit
     */
    public void logAction(String claimId, String action, String source, String userId, String description) {
        logAction(claimId, action, source, userId, null, description);
    }

    /**
     * Enregistrer une action d'audit avec role utilisateur
     */
    public void logAction(String claimId, String action, String source, String userId, String userRole, String description) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setClaimId(claimId);
            auditLog.setAction(action);
            auditLog.setSource(source);
            auditLog.setUserId(userId);
            auditLog.setUserRole(userRole);
            auditLog.setDescription(description);
            auditLog.setTimestamp(LocalDateTime.now());

            // Récupérer les informations HTTP si disponibles
            try {
                ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attrs != null) {
                    HttpServletRequest request = attrs.getRequest();
                    auditLog.setIpAddress(getClientIp(request));
                    auditLog.setUserAgent(request.getHeader("User-Agent"));
                }
            } catch (Exception e) {
                log.debug("✅ HTTP context not available for audit");
            }

            auditLogRepository.save(auditLog);
            log.info("📝 Audit logged - Action: {} - Claim: {} - User: {}", action, claimId, userId);
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'enregistrement d'audit: {}", e.getMessage());
        }
    }

    /**
     * Enregistrer une action avec différences (pour les modifications)
     */
    public void logActionWithChanges(String claimId, String action, String source, String userId,
                                     String description, String previousValue, String newValue) {
        logActionWithChanges(claimId, action, source, userId, null, description, previousValue, newValue);
    }

    /**
     * Enregistrer une action avec différences (pour les modifications) + role utilisateur
     */
    public void logActionWithChanges(String claimId, String action, String source, String userId, String userRole,
                                     String description, String previousValue, String newValue) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setClaimId(claimId);
            auditLog.setAction(action);
            auditLog.setSource(source);
            auditLog.setUserId(userId);
            auditLog.setUserRole(userRole);
            auditLog.setDescription(description);
            auditLog.setPreviousValue(previousValue);
            auditLog.setNewValue(newValue);
            auditLog.setTimestamp(LocalDateTime.now());

            try {
                ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attrs != null) {
                    HttpServletRequest request = attrs.getRequest();
                    auditLog.setIpAddress(getClientIp(request));
                    auditLog.setUserAgent(request.getHeader("User-Agent"));
                }
            } catch (Exception e) {
                log.debug("✅ HTTP context not available for audit");
            }

            auditLogRepository.save(auditLog);
            log.info("📝 Audit logged (with changes) - Action: {} - From: {} -> To: {}", 
                action, previousValue, newValue);
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'enregistrement d'audit avec changements: {}", e.getMessage());
        }
    }

    /**
     * Récupérer l'historique d'audit pour une réclamation
     */
    public List<AuditLog> getClaimAuditHistory(String claimId) {
        return auditLogRepository.findByClaimIdOrderByTimestampDesc(claimId);
    }

    /**
     * Récupérer les actions d'un utilisateur
     */
    public List<AuditLog> getUserAuditHistory(String userId) {
        return auditLogRepository.findByUserIdOrderByTimestampDesc(userId);
    }

    /**
     * Récupérer toutes les actions d'un type spécifique
     */
    public List<AuditLog> getActionHistory(String action) {
        return auditLogRepository.findByActionOrderByTimestampDesc(action);
    }

    /**
     * Récupérer les logs pour une période
     */
    public List<AuditLog> getAuditsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogRepository.findByTimestampBetweenOrderByTimestampDesc(startDate, endDate);
    }

    /**
     * Extraire l'adresse IP du client
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0];
        }
        return request.getRemoteAddr();
    }

    /**
     * Actions d'audit courantes
     */
    public static class AuditActions {
        public static final String CLAIM_CREATED = "CLAIM_CREATED";
        public static final String CLAIM_UPDATED = "CLAIM_UPDATED";
        public static final String CLAIM_READ = "CLAIM_READ";
        public static final String ASSIGNED_TO_N2 = "ASSIGNED_TO_N2";
        public static final String ASSIGNED_TO_DEVELOPER = "ASSIGNED_TO_DEVELOPER";
        public static final String STATUS_CHANGED = "STATUS_CHANGED";
        public static final String REPLY_SENT = "REPLY_SENT";
        public static final String RETURNED_TO_OPERATOR = "RETURNED_TO_OPERATOR";
        public static final String COMMENT_ADDED = "COMMENT_ADDED";
        public static final String CLAIM_DELETED = "CLAIM_DELETED";
    }

    /**
     * Sources d'audit courantes
     */
    public static class AuditSources {
        public static final String EMAIL = "EMAIL";
        public static final String USER_ACTION = "USER_ACTION";
        public static final String SYSTEM = "SYSTEM";
        public static final String API = "API";
    }
}
