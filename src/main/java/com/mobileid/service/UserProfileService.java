package com.mobileid.service;

import com.mobileid.document.UserProfile;
import com.mobileid.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    /**
     * Sauvegarde ou met à jour le profil utilisateur
     *
     * @param profile le profil utilisateur à sauvegarder ou mettre à jour
     * @return le profil utilisateur sauvegardé ou mis à jour
     */
    public UserProfile saveOrUpdateProfile(UserProfile profile) {
        log.info("Sauvegarde ou mise à jour du profil utilisateur: {}", profile.getKeycloakId());

        Optional<UserProfile> existingProfile = userProfileRepository.findByKeycloakId(profile.getKeycloakId());

        if (existingProfile.isPresent()) {
            // Mise à jour du profil existant
            UserProfile existingUser = existingProfile.get();
            existingUser.setUsername(profile.getUsername());
            existingUser.setEmail(profile.getEmail());
            existingUser.setFirstName(profile.getFirstName());
            existingUser.setLastName(profile.getLastName());
            existingUser.setFullName(profile.getFullName());
            existingUser.setRoles(profile.getRoles());
            existingUser.setLastLogin(LocalDateTime.now());
            existingUser.setUpdatedAt(LocalDateTime.now());
            log.info("Profil utilisateur mis à jour: {}", existingUser.getKeycloakId());
            return userProfileRepository.save(existingUser);
        } else {
            // Création d'un nouveau profil
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());
            profile.setLastLogin(LocalDateTime.now());
            log.info("Nouveau profil utilisateur créé: {}", profile.getKeycloakId());
            return userProfileRepository.save(profile);
        }
    }

    /**
     * Récupère le profil utilisateur par son identifiant Keycloak
     *
     * @param keycloakId l'identifiant Keycloak
     * @return le profil utilisateur si trouvé
     */
    public Optional<UserProfile> getProfileByKeycloakId(String keycloakId) {
        return userProfileRepository.findByKeycloakId(keycloakId);
    }

    /**
     * Alias pour getProfileByKeycloakId (pour cohérence avec le repository)
     */
    public Optional<UserProfile> findByKeycloakId(String keycloakId) {
        return getProfileByKeycloakId(keycloakId);
    }

    /**
     * Récupère le profil utilisateur par son email
     *
     * @param email l'adresse email
     * @return le profil utilisateur si trouvé
     */
    public Optional<UserProfile> getProfileByEmail(String email) {
        return userProfileRepository.findByEmail(email);
    }

    /**
     * Supprime le profil utilisateur
     *
     * @param keycloakId l'identifiant Keycloak
     */
    public void deleteProfile(String keycloakId) {
        Optional<UserProfile> profile = userProfileRepository.findByKeycloakId(keycloakId);
        if (profile.isPresent()) {
            userProfileRepository.deleteById(profile.get().getId());
            log.info("Profil utilisateur supprimé: {}", keycloakId);
        }
    }
}
