package com.anushka.reconagent.candidates;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CandidateGeneratorService {

    private static final int MAX_CANDIDATES = 3;
    private final AuditTrailService auditTrailService;

    public CandidateGeneratorService(AuditTrailService auditTrailService) {
        this.auditTrailService = auditTrailService;
    }

    public List<Exception> processCandidateGeneration(List<Exception> exceptions,
                                                       List<SettlementRecord> settlements,
                                                       List<LedgerRecord> ledgerRecords) {

        Map<String, SettlementRecord> settlementMap = settlements.stream()
                .collect(Collectors.toMap(SettlementRecord::getSettlementId, Function.identity(), (a, b) -> a));

        Map<String, LedgerRecord> ledgerMap = ledgerRecords.stream()
                .collect(Collectors.toMap(LedgerRecord::getOrderId, Function.identity(), (a, b) -> a));

        for (Exception exception : exceptions) {
            SettlementRecord settlement = settlementMap.get(exception.getSettlementId());
            List<String> rawCandidateIds = exception.getCandidateOrderIds();

            if (rawCandidateIds == null || rawCandidateIds.isEmpty() || settlement == null) {
                auditTrailService.recordStage(
                        exception.getSettlementId(),
                        "CANDIDATE_GEN",
                        "EMPTY",
                        "Zero candidates found for exception code " + exception.getExceptionCode()
                );
                continue;
            }

            List<LedgerRecord> candidates = rawCandidateIds.stream()
                    .map(ledgerMap::get)
                    .filter(l -> l != null)
                    .collect(Collectors.toList());

            // Rank candidates
            Comparator<LedgerRecord> comparator = (l1, l2) -> {
                // 1. Amount proximity
                BigDecimal diff1 = settlement.getSettledAmount() != null && l1.getAmount() != null
                        ? settlement.getSettledAmount().subtract(l1.getAmount()).abs()
                        : BigDecimal.valueOf(Long.MAX_VALUE);
                BigDecimal diff2 = settlement.getSettledAmount() != null && l2.getAmount() != null
                        ? settlement.getSettledAmount().subtract(l2.getAmount()).abs()
                        : BigDecimal.valueOf(Long.MAX_VALUE);
                int amtComp = diff1.compareTo(diff2);
                if (amtComp != 0) return amtComp;

                // 2. Date proximity
                long days1 = settlement.getSettlementDate() != null && l1.getOrderDate() != null
                        ? Math.abs(ChronoUnit.DAYS.between(settlement.getSettlementDate(), l1.getOrderDate()))
                        : Long.MAX_VALUE;
                long days2 = settlement.getSettlementDate() != null && l2.getOrderDate() != null
                        ? Math.abs(ChronoUnit.DAYS.between(settlement.getSettlementDate(), l2.getOrderDate()))
                        : Long.MAX_VALUE;
                return Long.compare(days1, days2);
            };

            List<String> rankedOrderIds = candidates.stream()
                    .sorted(comparator)
                    .limit(MAX_CANDIDATES)
                    .map(LedgerRecord::getOrderId)
                    .collect(Collectors.toList());

            exception.setCandidateOrderIds(rankedOrderIds);

            auditTrailService.recordStage(
                    exception.getSettlementId(),
                    "CANDIDATE_GEN",
                    "PASS",
                    "Ranked candidates (capped at top " + MAX_CANDIDATES + "): " + String.join(", ", rankedOrderIds)
            );
        }

        return exceptions;
    }
}
