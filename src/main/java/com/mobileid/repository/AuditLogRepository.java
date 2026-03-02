package com.mobileid.repository;

import com.mobileid.document.AuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository pour les audit logs
 * Traçabilité et conformité des actions effectuées sur les réclamations
 */
@Repository
public interface AuditLogRepository extends MongoRepository<AuditLog, String> {

    /**
     * Récupère tous les logs audit pour une réclamation
     * @param claimId ID de la réclamation
     * @return Liste des logs, triée par date décroissante
     */
    List<AuditLog> findByClaimIdOrderByTimestampDesc(String claimId);

    /**
     * Récupère tous les logs audit d'un utilisateur
     * @param userId Email de l'utilisateur
     * @return Liste des logs de cet utilisateur
     */
    List<AuditLog> findByUserIdOrderByTimestampDesc(String userId);

    /**
     * Récupère les logs audit d'une action spécifique
     * @param action Type d'action (CREATED, ASSIGNED, etc.)
     * @return Liste des logs pour cette action
     */
    List<AuditLog> findByActionOrderByTimestampDesc(String action);

    /**
     * Récupère les logs audit pour une période
     * @param startDate Date de début
     * @param endDate Date de fin
     * @return Liste des logs dans cette période
     */
    List<AuditLog> findByTimestampBetweenOrderByTimestampDesc(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Recherche combinée: réclamation + action
     * @param claimId ID de la réclamation
     * @param action Action
     * @return Liste des logs matching
     */
    @Query("{ 'claimId': ?0, 'action': ?1 }")
    List<AuditLog> findByClaimAndAction(String claimId, String action);

    /**
     * Compte les logs pour un utilisateur
     * @param userId Email de l'utilisateur
     * @return Nombre de logs
     */
    long countByUserId(String userId);

    /**
     * Récupère les logs d'une source (EMAIL, USER, SYSTEM)
     * @param source Source de l'action
     * @return Liste des logs
     */
    List<AuditLog> findBySourceOrderByTimestampDesc(String source);
}
