package com.anushka.reconagent.exceptions;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.exceptions.classifiers.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class ExceptionClassifierService {

    private final ReconciliationProperties properties;
    private final AuditTrailService auditTrailService;
    private final List<ExceptionDetector> detectors;
    private final AtomicInteger exceptionCounter = new AtomicInteger(1);

    public ExceptionClassifierService(ReconciliationProperties properties,
                                      AuditTrailService auditTrailService,
                                      DuplicateDetector duplicateDetector,
                                      SplitSettlementDetector splitDetector,
                                      FeeTaxMismatchDetector feeTaxDetector,
                                      RoundingDifferenceDetector roundingDetector,
                                      OrphanDetector orphanDetector) {
        this.properties = properties;
        this.auditTrailService = auditTrailService;
        this.detectors = Arrays.asList(duplicateDetector, splitDetector, feeTaxDetector, roundingDetector, orphanDetector);
    }

    public List<Exception> classifyExceptions(List<SettlementRecord> unmatchedSettlements,
                                              List<SettlementRecord> allSettlements,
                                              List<LedgerRecord> unmatchedLedger) {
        List<Exception> exceptions = new ArrayList<>();

        for (SettlementRecord settlement : unmatchedSettlements) {
            ClassifierResult result = null;
            for (ExceptionDetector detector : detectors) {
                result = detector.detect(settlement, allSettlements, unmatchedLedger, properties);
                if (result != null) {
                    auditTrailService.recordStage(
                            settlement.getSettlementId(),
                            "CLASSIFIER",
                            result.getType().name(),
                            result.getDetail()
                    );
                    break;
                }
            }

            if (result != null) {
                String code = String.format("EX-%03d", exceptionCounter.getAndIncrement());
                List<String> candidateOrderIds = result.getCandidates().stream()
                        .map(LedgerRecord::getOrderId)
                        .collect(Collectors.toList());

                Exception exception = new Exception(
                        code,
                        settlement.getSettlementId(),
                        result.getType(),
                        candidateOrderIds,
                        false,
                        null
                );
                exceptions.add(exception);
            }
        }

        return exceptions;
    }
}
