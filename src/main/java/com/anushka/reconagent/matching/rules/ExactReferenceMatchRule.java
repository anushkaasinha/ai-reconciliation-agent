package com.anushka.reconagent.matching.rules;

import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.MatchResult;
import com.anushka.reconagent.domain.MatchStatus;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.matching.MatchRule;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class ExactReferenceMatchRule implements MatchRule {

    @Override
    public String getRuleName() {
        return "EXACT_REFERENCE_MATCH";
    }

    @Override
    public MatchResult findMatch(SettlementRecord settlement, List<LedgerRecord> unmatchedLedger, ReconciliationProperties properties) {
        if (settlement == null || unmatchedLedger == null) return null;

        for (LedgerRecord ledger : unmatchedLedger) {
            if (ledger.getPaymentId() != null && !ledger.getPaymentId().trim().isEmpty()) {
                String paymentId = ledger.getPaymentId().trim();
                // Check if paymentId matches settlementId or utr or explicitly linked reference
                if (paymentId.equalsIgnoreCase(settlement.getSettlementId()) ||
                    (settlement.getUtr() != null && paymentId.equalsIgnoreCase(settlement.getUtr()))) {
                    return new MatchResult(
                            settlement.getSettlementId(),
                            Collections.singletonList(ledger.getOrderId()),
                            MatchStatus.MATCHED,
                            1.0,
                            "Exact payment reference match on ID: " + paymentId
                    );
                }
            }
        }
        return null;
    }
}
