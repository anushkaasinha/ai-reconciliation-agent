package com.anushka.reconagent.exceptions.classifiers;

import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.ExceptionType;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.exceptions.ClassifierResult;
import com.anushka.reconagent.exceptions.ExceptionDetector;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class SplitSettlementDetector implements ExceptionDetector {

    @Override
    public ClassifierResult detect(SettlementRecord settlement, List<SettlementRecord> allSettlements, List<LedgerRecord> unmatchedLedger, ReconciliationProperties properties) {
        if (settlement == null || unmatchedLedger == null || settlement.getSettledAmount() == null) return null;

        BigDecimal targetAmount = settlement.getSettledAmount();
        BigDecimal tolerance = properties.getRoundingTolerance();
        int windowDays = properties.getDateWindowDays();
        int maxCandidates = properties.getSplitSettlementMaxCandidates();

        // 1. Filter ledger entries within date window
        List<LedgerRecord> windowLedger = unmatchedLedger.stream()
                .filter(l -> l.getAmount() != null && l.getOrderDate() != null && settlement.getSettlementDate() != null)
                .filter(l -> Math.abs(ChronoUnit.DAYS.between(settlement.getSettlementDate(), l.getOrderDate())) <= windowDays)
                .collect(Collectors.toList());

        if (windowLedger.size() < 2) {
            return null;
        }

        // 2. Combinatorial subset-sum for combination sizes 2 to maxCandidates
        List<LedgerRecord> bestMatch = findSubsetSum(windowLedger, targetAmount, tolerance, maxCandidates);
        if (bestMatch != null && !bestMatch.isEmpty()) {
            BigDecimal sum = bestMatch.stream().map(LedgerRecord::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            String detail = String.format("Split settlement detected: %d ledger records sum to ₹%s (Settlement: ₹%s, diff: ₹%s)",
                    bestMatch.size(), sum, targetAmount, targetAmount.subtract(sum).abs());
            return new ClassifierResult(ExceptionType.SPLIT_SETTLEMENT, bestMatch, detail);
        }

        return null;
    }

    private List<LedgerRecord> findSubsetSum(List<LedgerRecord> items, BigDecimal target, BigDecimal tolerance, int maxK) {
        for (int k = 2; k <= Math.min(maxK, items.size()); k++) {
            List<LedgerRecord> result = new ArrayList<>();
            if (combine(items, 0, k, target, tolerance, new ArrayList<>(), result)) {
                return result;
            }
        }
        return null;
    }

    private boolean combine(List<LedgerRecord> items, int start, int k, BigDecimal target, BigDecimal tolerance,
                            List<LedgerRecord> current, List<LedgerRecord> result) {
        if (current.size() == k) {
            BigDecimal sum = current.stream().map(LedgerRecord::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (sum.subtract(target).abs().compareTo(tolerance) <= 0) {
                result.addAll(current);
                return true;
            }
            return false;
        }

        for (int i = start; i < items.size(); i++) {
            current.add(items.get(i));
            if (combine(items, i + 1, k, target, tolerance, current, result)) {
                return true;
            }
            current.remove(current.size() - 1);
        }
        return false;
    }
}
