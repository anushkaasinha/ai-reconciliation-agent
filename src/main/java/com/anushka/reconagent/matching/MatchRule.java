package com.anushka.reconagent.matching;

import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.MatchResult;
import com.anushka.reconagent.domain.SettlementRecord;

import java.util.List;

public interface MatchRule {
    String getRuleName();
    MatchResult findMatch(SettlementRecord settlement, List<LedgerRecord> unmatchedLedger, ReconciliationProperties properties);
}
