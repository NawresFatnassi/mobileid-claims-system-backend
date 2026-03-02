package com.mobileid.repository;

import com.mobileid.document.UserProfile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserProfileRepository extends MongoRepository<UserProfile, String> {
    Optional<UserProfile> findByKeycloakId(String keycloakId);
    Optional<UserProfile> findByEmail(String email);
}
