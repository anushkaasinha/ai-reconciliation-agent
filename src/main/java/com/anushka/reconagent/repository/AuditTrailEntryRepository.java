package com.anushka.reconagent.repository;

import com.anushka.reconagent.domain.AuditTrailEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditTrailEntryRepository extends JpaRepository<AuditTrailEntry, Long> {
    List<AuditTrailEntry> findBySettlementIdOrderByTimestampAsc(String settlementId);
    List<AuditTrailEntry> findBySettlementId(String settlementId);
}
