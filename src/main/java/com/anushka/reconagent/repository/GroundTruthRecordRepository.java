package com.anushka.reconagent.repository;

import com.anushka.reconagent.domain.GroundTruthRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GroundTruthRecordRepository extends JpaRepository<GroundTruthRecord, Long> {
    Optional<GroundTruthRecord> findBySettlementId(String settlementId);
}
