package com.anushka.reconagent.matching;

import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.MatchResult;
import com.anushka.reconagent.domain.SettlementRecord;

import java.util.List;

public class DeterministicMatchOutcome {

    private final List<MatchResult> matchedResults;
    private final List<SettlementRecord> unmatchedSettlements;
    private final List<LedgerRecord> unmatchedLedger;

    public DeterministicMatchOutcome(List<MatchResult> matchedResults,
                                       List<SettlementRecord> unmatchedSettlements,
                                       List<LedgerRecord> unmatchedLedger) {
        this.matchedResults = matchedResults;
        this.unmatchedSettlements = unmatchedSettlements;
        this.unmatchedLedger = unmatchedLedger;
    }

    public List<MatchResult> getMatchedResults() { return matchedResults; }
    public List<SettlementRecord> getUnmatchedSettlements() { return unmatchedSettlements; }
    public List<LedgerRecord> getUnmatchedLedger() { return unmatchedLedger; }
}
