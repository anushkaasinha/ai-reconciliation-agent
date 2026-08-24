package com.anushka.reconagent.repository;

import com.anushka.reconagent.domain.MatchResult;
import com.anushka.reconagent.domain.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {
    Optional<MatchResult> findBySettlementId(String settlementId);
    List<MatchResult> findByStatus(MatchStatus status);
}
