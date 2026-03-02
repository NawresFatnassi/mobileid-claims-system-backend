package com.mobileid.service;

import com.mobileid.document.Claim;
import com.mobileid.document.ClaimComment;
import com.mobileid.document.UserProfile;
import com.mobileid.dto.ClaimCommentDto;
import com.mobileid.dto.ClaimRequest;
import com.mobileid.enums.ClaimCategory;
import com.mobileid.enums.ClaimLevel;
import com.mobileid.enums.ClaimStatus;
import com.mobileid.enums.CommentType;
import com.mobileid.enums.Priority;
import com.mobileid.repository.ClaimRepository;
import com.mobileid.repository.UserProfileRepository;
import com.mobileid.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ClaimService {

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Récupère les emails de tous les administrateurs du système
     */
    public List<String> getAllAdminEmails() {
        try {
            // Chercher tous les profils avec le rôle "admin"
            List<UserProfile> allUsers = userProfileRepository.findAll();
            System.out.println("🔍 Total users in database: " + allUsers.size());
            
            List<String> adminEmails = allUsers.stream()
                    .filter(profile -> {
                        boolean isAdmin = profile.getRoles() != null && 
                            profile.getRoles().stream()
                                    .anyMatch(role -> "admin".equalsIgnoreCase(role) || 
                                             "Super Administrateur".equalsIgnoreCase(role));
                        if (isAdmin) {
                            System.out.println("  ✅ Found admin: " + profile.getEmail() + " with roles: " + profile.getRoles());
                        }
                        return isAdmin;
                    })
                    .map(UserProfile::getEmail)
                    .collect(Collectors.toList());
            
            System.out.println("👨‍💼 Total admins found: " + adminEmails.size());
            return adminEmails;
        } catch (Exception e) {
            System.out.println("⚠️ Error fetching admin emails: " + e.getMessage());
            e.printStackTrace();
            // Si erreur, retourner liste vide
            return new ArrayList<>();
        }
    }

    public Claim createClaim(ClaimRequest request) {
        Claim claim = new Claim();

        long count = claimRepository.count();
        claim.setId(String.format("REC-2026-%03d", count + 1));

        claim.setCitizen(request.getCitizen());
        claim.setEmail(request.getEmail());
        claim.setDescription(request.getDescription());
        claim.setPhone(request.getPhone());
        claim.setCin(request.getCin());
        claim.setIaConfidence(request.getIaConfidence());
        claim.setIaSuggestedLevel(request.getIaSuggestedLevel());
        claim.setAssignedTo(request.getAssignedTo());
        claim.setAssignedDeveloper(request.getAssignedDeveloper());

        if (request.getCategory() != null) {
            claim.setCategory(ClaimCategory.fromDisplayName(request.getCategory()));
        }
        if (request.getLevel() != null) {
            claim.setLevel(ClaimLevel.fromDisplayName(request.getLevel()));
        }
        if (request.getPriority() != null) {
            claim.setPriority(Priority.fromDisplayName(request.getPriority()));
        }

        return claimRepository.save(claim);
    }

    public List<Claim> getAllClaims(String userRole, String userEmail) {
        // Normaliser le rôle (accepter les formats Keycloak ET français)
        String normalizedRole = userRole != null ? userRole.toLowerCase().trim() : "";
        
        System.out.println("⚙️ getAllClaims() - Role: " + userRole + " (normalized: " + normalizedRole + ")");
        System.out.println("⚙️ getAllClaims() - Email: " + userEmail);
        
        // Admin: voir toutes les réclamations
        if (normalizedRole.equals("admin") || "Super Administrateur".equals(userRole)) {
            List<Claim> allClaims = claimRepository.findAll();
            System.out.println("👨‍💼 Admin user - returning all " + allClaims.size() + " claims");
            return allClaims;
        } 
        // Opérateur: voir les réclamations qu'il a créées (operatorEmail) ou qui lui sont assignées (assignedTo)
        else if (normalizedRole.equals("operator") || "Opérateur BRC".equals(userRole)) {
            System.out.println("👤 Operator user - fetching claims...");
            
            List<Claim> claimsAssignedToMe = claimRepository.findByAssignedTo(userEmail);
            System.out.println("  - Claims assigned to me: " + claimsAssignedToMe.size());
            
            List<Claim> allClaims = claimRepository.findAll();
            System.out.println("  - Total claims in database: " + allClaims.size());
            
            // Combiner: assignedTo = mon email OU operatorEmail = mon email
            List<Claim> claimsCreatedByMe = allClaims.stream()
                    .filter(c -> {
                        boolean isMyCreation = userEmail != null && userEmail.equals(c.getOperatorEmail());
                        if (isMyCreation) {
                            System.out.println("    ✅ Found claim created by me: " + c.getId() + " (operatorEmail: " + c.getOperatorEmail() + ")");
                        }
                        return isMyCreation;
                    })
                    .collect(Collectors.toList());
            
            System.out.println("  - Claims created by me: " + claimsCreatedByMe.size());
            
            // Fusionner les deux listes en évitant les doublons
            claimsAssignedToMe.addAll(claimsCreatedByMe.stream()
                    .filter(c -> !claimsAssignedToMe.contains(c))
                    .collect(Collectors.toList()));
            
            System.out.println("  - Total claims returned: " + claimsAssignedToMe.size());
            return claimsAssignedToMe;
        } 
        // Développeur: voir les LEVEL 2 et 3 qui lui sont assignées
        else if (normalizedRole.equals("developer") || normalizedRole.equals("développeur")) {
            List<ClaimLevel> devLevels = Arrays.asList(ClaimLevel.LEVEL_2, ClaimLevel.LEVEL_3);
            return claimRepository.findByLevelIn(devLevels).stream()
                    .filter(c -> userEmail != null && userEmail.equals(c.getAssignedDeveloper()))
                    .collect(Collectors.toList());
        }
        // Responsable N2: voir les réclamations qui lui sont assignées
        else if (normalizedRole.equals("responsable_n2") || normalizedRole.contains("responsable")) {
            if (userEmail == null || userEmail.isBlank()) {
                return new ArrayList<>();
            }
            return claimRepository.findByAssignedTo(userEmail);
        }
        return new ArrayList<>();
    }

    public Claim getClaimById(String id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réclamation non trouvée: " + id));
    }

    public Claim updateClaim(String id, ClaimRequest request) {
        Claim claim = getClaimById(id);

        claim.setCitizen(request.getCitizen());
        claim.setEmail(request.getEmail());
        claim.setDescription(request.getDescription());
        claim.setPhone(request.getPhone());
        claim.setCin(request.getCin());
        claim.setAssignedTo(request.getAssignedTo());
        claim.setAssignedDeveloper(request.getAssignedDeveloper());

        if (request.getCategory() != null) {
            claim.setCategory(ClaimCategory.fromDisplayName(request.getCategory()));
        }
        if (request.getLevel() != null) {
            claim.setLevel(ClaimLevel.fromDisplayName(request.getLevel()));
        }
        if (request.getPriority() != null) {
            claim.setPriority(Priority.fromDisplayName(request.getPriority()));
        }

        return claimRepository.save(claim);
    }

    public void deleteClaim(String id) {
        claimRepository.deleteById(id);
    }

    public Claim addComment(String claimId, ClaimCommentDto commentDto) {
        Claim claim = getClaimById(claimId);

        ClaimComment comment = new ClaimComment();
        comment.setClaimId(claimId);
        comment.setAuthor(commentDto.getAuthor());
        comment.setAuthorRole(commentDto.getAuthorRole());
        comment.setMessage(commentDto.getMessage());
        if (commentDto.getType() != null) {
            comment.setType(CommentType.fromDisplayName(commentDto.getType()));
        }

        claim.addComment(comment);
        return claimRepository.save(claim);
    }

    public Claim updateStatus(String claimId, String status) {
        Claim claim = getClaimById(claimId);
        claim.setStatus(ClaimStatus.fromDisplayName(status));
        return claimRepository.save(claim);
    }

    public Map<String, Integer> getStatistics(String userRole, String userEmail) {
        List<Claim> claims = getAllClaims(userRole, userEmail);

        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", claims.size());
        stats.put("enAttente", (int) claims.stream().filter(c -> c.getStatus() == ClaimStatus.EN_ATTENTE).count());
        stats.put("enCours", (int) claims.stream().filter(c -> c.getStatus() == ClaimStatus.EN_COURS).count());
        stats.put("resolues", (int) claims.stream().filter(c -> c.getStatus() == ClaimStatus.RESOLU).count());
        stats.put("anomalies", (int) claims.stream().filter(c -> c.getStatus() == ClaimStatus.ANOMALIES).count());

        return stats;
    }

    /**
     * Récupérer TOUTES les réclamations non lues pour un utilisateur
     * - Pour les opérateurs: claims non lues qu'ils peuvent voir (assignées ou créées par eux)
     * - Pour les admins: toutes les claims non lues
     */
    public List<Claim> getUnreadClaims(String userEmail, String userRole) {
        try {
            List<Claim> allUnread = claimRepository.findAll().stream()
                    .filter(c -> !c.isRead())  // Uniquement les non lues
                    .collect(Collectors.toList());
            
            System.out.println("📖 Total unread claims in DB: " + allUnread.size());
            
            // Filtrer selon le rôle
            if (userRole != null && (userRole.contains("admin") || userRole.contains("Admin"))) {
                // Les admins voient TOUTES les non lues
                System.out.println("👨‍💼 Admin user - returning all " + allUnread.size() + " unread claims");
                return allUnread;
            } else {
                // Les opérateurs voient uniquement celles assignées à eux ou créées par eux
                List<Claim> operatorUnread = allUnread.stream()
                        .filter(c -> {
                            boolean assignedToMe = userEmail != null && userEmail.equals(c.getAssignedTo());
                            boolean createdByMe = userEmail != null && userEmail.equals(c.getOperatorEmail());
                            return assignedToMe || createdByMe;
                        })
                        .collect(Collectors.toList());
                        
                System.out.println("👤 Operator " + userEmail + " - found " + operatorUnread.size() + " unread claims");
                return operatorUnread;
            }
        } catch (Exception e) {
            System.out.println("⚠️ Error fetching unread claims: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
