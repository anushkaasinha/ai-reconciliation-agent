package com.anushka.reconagent.matching;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.MatchResult;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.matching.rules.AmountDateWindowMatchRule;
import com.anushka.reconagent.matching.rules.ExactReferenceMatchRule;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DeterministicMatcherService {

    private final ReconciliationProperties properties;
    private final AuditTrailService auditTrailService;
    private final List<MatchRule> rules;

    public DeterministicMatcherService(ReconciliationProperties properties,
                                       AuditTrailService auditTrailService,
                                       ExactReferenceMatchRule exactRefRule,
                                       AmountDateWindowMatchRule amountDateRule) {
        this.properties = properties;
        this.auditTrailService = auditTrailService;
        this.rules = Arrays.asList(exactRefRule, amountDateRule);
    }

    public DeterministicMatchOutcome process(List<SettlementRecord> settlements, List<LedgerRecord> ledgerRecords) {
        List<MatchResult> matchedResults = new ArrayList<>();
        List<SettlementRecord> unmatchedSettlements = new ArrayList<>();
        List<LedgerRecord> unmatchedLedger = new ArrayList<>(ledgerRecords);

        Map<String, LedgerRecord> ledgerByOrderId = ledgerRecords.stream()
                .collect(Collectors.toMap(LedgerRecord::getOrderId, Function.identity(), (a, b) -> a));

        for (SettlementRecord settlement : settlements) {
            MatchResult match = null;
            for (MatchRule rule : rules) {
                match = rule.findMatch(settlement, unmatchedLedger, properties);
                if (match != null) {
                    auditTrailService.recordStage(
                            settlement.getSettlementId(),
                            rule.getRuleName(),
                            "PASS",
                            match.getReason()
                    );
                    break;
                } else {
                    auditTrailService.recordStage(
                            settlement.getSettlementId(),
                            rule.getRuleName(),
                            "FAIL",
                            "No match found under rule criteria"
                    );
                }
            }

            if (match != null) {
                matchedResults.add(match);
                // Remove matched orders from pool
                for (String orderId : match.getMatchedOrderIds()) {
                    unmatchedLedger.removeIf(l -> l.getOrderId().equalsIgnoreCase(orderId));
                }
            } else {
                unmatchedSettlements.add(settlement);
            }
        }

        return new DeterministicMatchOutcome(matchedResults, unmatchedSettlements, unmatchedLedger);
    }
}
