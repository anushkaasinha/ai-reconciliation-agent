package com.anushka.reconagent.audit;

import com.anushka.reconagent.domain.AuditTrailEntry;
import com.anushka.reconagent.repository.AuditTrailEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AuditTrailService {

    private final AuditTrailEntryRepository auditRepository;

    public AuditTrailService(AuditTrailEntryRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @Transactional
    public void recordStage(String settlementId, String stage, String outcome, String detail) {
        AuditTrailEntry entry = new AuditTrailEntry(
                settlementId,
                stage,
                outcome,
                detail,
                Instant.now()
        );
        auditRepository.save(entry);
    }

    public List<AuditTrailEntry> getAuditTrailForSettlement(String settlementId) {
        return auditRepository.findBySettlementIdOrderByTimestampAsc(settlementId);
    }
}
