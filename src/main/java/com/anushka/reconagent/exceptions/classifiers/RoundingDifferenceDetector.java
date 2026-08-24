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
import java.util.Collections;
import java.util.List;

@Component
public class RoundingDifferenceDetector implements ExceptionDetector {

    @Override
    public ClassifierResult detect(SettlementRecord settlement, List<SettlementRecord> allSettlements, List<LedgerRecord> unmatchedLedger, ReconciliationProperties properties) {
        if (settlement == null || unmatchedLedger == null || settlement.getSettledAmount() == null) return null;

        int windowDays = properties.getDateWindowDays();
        BigDecimal tolerance = properties.getRoundingTolerance();

        for (LedgerRecord ledger : unmatchedLedger) {
            if (ledger.getAmount() == null || ledger.getOrderDate() == null || settlement.getSettlementDate() == null) {
                continue;
            }

            long daysApart = Math.abs(ChronoUnit.DAYS.between(settlement.getSettlementDate(), ledger.getOrderDate()));
            if (daysApart > windowDays) continue;

            BigDecimal diff = settlement.getSettledAmount().subtract(ledger.getAmount()).abs();
            if (diff.compareTo(BigDecimal.ZERO) > 0 && diff.compareTo(tolerance) <= 0) {
                return new ClassifierResult(
                        ExceptionType.ROUNDING_DIFF,
                        Collections.singletonList(ledger),
                        String.format("Rounding difference of ₹%s detected between settlement ₹%s and ledger ₹%s",
                                diff, settlement.getSettledAmount(), ledger.getAmount())
                );
            }
        }
        return null;
    }
}
