package com.anushka.reconagent.exceptions.classifiers;

import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.ExceptionType;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.exceptions.ClassifierResult;
import com.anushka.reconagent.exceptions.ExceptionDetector;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class OrphanDetector implements ExceptionDetector {

    @Override
    public ClassifierResult detect(SettlementRecord settlement, List<SettlementRecord> allSettlements, List<LedgerRecord> unmatchedLedger, ReconciliationProperties properties) {
        // Fallback detector when no other classifier finds candidates
        return new ClassifierResult(
                ExceptionType.ORPHAN_SETTLEMENT,
                Collections.emptyList(),
                "Orphan settlement: No plausible candidate ledger records found within search parameters"
        );
    }
}
