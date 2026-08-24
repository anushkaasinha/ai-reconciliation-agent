package com.anushka.reconagent.matching.rules;

import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.MatchResult;
import com.anushka.reconagent.domain.MatchStatus;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.matching.MatchRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class AmountDateWindowMatchRule implements MatchRule {

    @Override
    public String getRuleName() {
        return "AMOUNT_DATE_WINDOW_MATCH";
    }

    @Override
    public MatchResult findMatch(SettlementRecord settlement, List<LedgerRecord> unmatchedLedger, ReconciliationProperties properties) {
        if (settlement == null || unmatchedLedger == null || settlement.getSettledAmount() == null) return null;

        BigDecimal tolerance = properties.getRoundingTolerance();
        int windowDays = properties.getDateWindowDays();

        List<LedgerRecord> candidates = new ArrayList<>();
        for (LedgerRecord ledger : unmatchedLedger) {
            if (ledger.getAmount() == null || ledger.getOrderDate() == null || settlement.getSettlementDate() == null) {
                continue;
            }

            BigDecimal diff = settlement.getSettledAmount().subtract(ledger.getAmount()).abs();
            long daysApart = Math.abs(ChronoUnit.DAYS.between(settlement.getSettlementDate(), ledger.getOrderDate()));

            if (diff.compareTo(tolerance) <= 0 && daysApart <= windowDays) {
                candidates.add(ledger);
            }
        }

        // Only match deterministically if there is exactly ONE clear candidate
        if (candidates.size() == 1) {
            LedgerRecord match = candidates.get(0);
            return new MatchResult(
                    settlement.getSettlementId(),
                    Collections.singletonList(match.getOrderId()),
                    MatchStatus.MATCHED,
                    1.0,
                    String.format("Exact amount (₹%s vs ₹%s) and date-window (%s vs %s) match",
                            settlement.getSettledAmount(), match.getAmount(),
                            settlement.getSettlementDate(), match.getOrderDate())
            );
        }

        return null;
    }
}
