package com.anushka.reconagent.exceptions.classifiers;

import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.ExceptionType;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.exceptions.ClassifierResult;
import com.anushka.reconagent.exceptions.ExceptionDetector;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class DuplicateDetector implements ExceptionDetector {

    @Override
    public ClassifierResult detect(SettlementRecord settlement, List<SettlementRecord> allSettlements, List<LedgerRecord> unmatchedLedger, ReconciliationProperties properties) {
        if (settlement == null || allSettlements == null) return null;

        // Check if there are other settlements with same UTR or same amount & date
        long duplicateSettlementsCount = allSettlements.stream()
                .filter(s -> !s.getSettlementId().equalsIgnoreCase(settlement.getSettlementId()))
                .filter(s -> (s.getUtr() != null && settlement.getUtr() != null && s.getUtr().equalsIgnoreCase(settlement.getUtr())) ||
                             (s.getSettledAmount() != null && s.getSettledAmount().compareTo(settlement.getSettledAmount()) == 0 &&
                              s.getSettlementDate() != null && s.getSettlementDate().equals(settlement.getSettlementDate())))
                .count();

        if (duplicateSettlementsCount > 0) {
            List<LedgerRecord> matchingCandidates = new ArrayList<>();
            for (LedgerRecord l : unmatchedLedger) {
                if (l.getAmount() != null && l.getAmount().compareTo(settlement.getSettledAmount()) == 0) {
                    matchingCandidates.add(l);
                }
            }
            return new ClassifierResult(
                    ExceptionType.DUPLICATE,
                    matchingCandidates,
                    "Duplicate settlement entry detected (identical UTR, amount or date with " + duplicateSettlementsCount + " other settlements)"
            );
        }

        return null;
    }
}
