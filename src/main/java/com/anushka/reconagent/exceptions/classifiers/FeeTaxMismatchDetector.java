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
import java.util.Collections;
import java.util.List;

@Component
public class FeeTaxMismatchDetector implements ExceptionDetector {

    @Override
    public ClassifierResult detect(SettlementRecord settlement, List<SettlementRecord> allSettlements, List<LedgerRecord> unmatchedLedger, ReconciliationProperties properties) {
        if (settlement == null || unmatchedLedger == null || settlement.getSettledAmount() == null) return null;

        int windowDays = properties.getDateWindowDays();
        BigDecimal expectedFeeTax = (settlement.getRazorpayFee() != null ? settlement.getRazorpayFee() : BigDecimal.ZERO)
                .add(settlement.getTax() != null ? settlement.getTax() : BigDecimal.ZERO);

        for (LedgerRecord ledger : unmatchedLedger) {
            if (ledger.getAmount() == null || ledger.getOrderDate() == null || settlement.getSettlementDate() == null) {
                continue;
            }

            long daysApart = Math.abs(ChronoUnit.DAYS.between(settlement.getSettlementDate(), ledger.getOrderDate()));
            if (daysApart > windowDays) continue;

            BigDecimal diff = ledger.getAmount().subtract(settlement.getSettledAmount());

            // Check if difference matches gross amount or fee + tax
            if (diff.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal feeDiff = diff.subtract(expectedFeeTax).abs();
                boolean isGrossMatch = settlement.getGrossAmount() != null &&
                        settlement.getGrossAmount().subtract(ledger.getAmount()).abs().compareTo(properties.getRoundingTolerance()) <= 0;

                if (feeDiff.compareTo(properties.getRoundingTolerance()) <= 0 || isGrossMatch) {
                    return new ClassifierResult(
                            ExceptionType.FEE_TAX_MISMATCH,
                            Collections.singletonList(ledger),
                            String.format("Fee/tax mismatch detected: Ledger amount ₹%s vs Settlement settled ₹%s (Fee+Tax: ₹%s, Diff: ₹%s)",
                                    ledger.getAmount(), settlement.getSettledAmount(), expectedFeeTax, diff)
                    );
                }
            }
        }
        return null;
    }
}
