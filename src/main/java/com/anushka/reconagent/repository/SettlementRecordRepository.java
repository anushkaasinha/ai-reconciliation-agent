package com.anushka.reconagent.repository;

import com.anushka.reconagent.domain.SettlementRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SettlementRecordRepository extends JpaRepository<SettlementRecord, Long> {
    Optional<SettlementRecord> findBySettlementId(String settlementId);
    List<SettlementRecord> findByUtr(String utr);
}
