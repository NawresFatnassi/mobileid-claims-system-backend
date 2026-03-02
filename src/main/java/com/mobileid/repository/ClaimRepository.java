package com.mobileid.repository;

import com.mobileid.document.Claim;
import com.mobileid.enums.ClaimLevel;
import com.mobileid.enums.ClaimStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ClaimRepository extends MongoRepository<Claim, String> {
    List<Claim> findByAssignedTo(String operator);
    List<Claim> findByAssignedDeveloper(String developer);
    List<Claim> findByStatus(ClaimStatus status);
    List<Claim> findByLevel(ClaimLevel level);
    List<Claim> findByLevelIn(List<ClaimLevel> levels);
}
