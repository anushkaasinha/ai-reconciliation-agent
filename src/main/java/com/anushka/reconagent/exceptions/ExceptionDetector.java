package com.anushka.reconagent.exceptions;

import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;

import java.util.List;

public interface ExceptionDetector {
    ClassifierResult detect(SettlementRecord settlement,
                            List<SettlementRecord> allSettlements,
                            List<LedgerRecord> unmatchedLedger,
                            ReconciliationProperties properties);
}
