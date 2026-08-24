package com.anushka.reconagent.exceptions;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.domain.ExceptionType;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.domain.TransactionType;
import com.anushka.reconagent.exceptions.classifiers.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;

class ExceptionClassifierServiceTest {

    private ExceptionClassifierService classifierService;

    @BeforeEach
    void setUp() {
        ReconciliationProperties props = new ReconciliationProperties();
        props.setDateWindowDays(3);
        props.setRoundingTolerance(new BigDecimal("1.00"));
        props.setSplitSettlementMaxCandidates(4);

        AuditTrailService auditTrailService = Mockito.mock(AuditTrailService.class);
        Mockito.doNothing().when(auditTrailService).recordStage(anyString(), anyString(), anyString(), anyString());

        DuplicateDetector duplicateDetector = new DuplicateDetector();
        SplitSettlementDetector splitDetector = new SplitSettlementDetector();
        FeeTaxMismatchDetector feeTaxDetector = new FeeTaxMismatchDetector();
        RoundingDifferenceDetector roundingDetector = new RoundingDifferenceDetector();
        OrphanDetector orphanDetector = new OrphanDetector();

        classifierService = new ExceptionClassifierService(props, auditTrailService, duplicateDetector, splitDetector, feeTaxDetector, roundingDetector, orphanDetector);
    }

    @Test
    void testClassifyOrphanSettlement() {
        SettlementRecord s1 = new SettlementRecord("SET_999", "UTR_999", TransactionType.PAYMENT,
                new BigDecimal("12345.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("12345.00"), LocalDate.of(2026, 8, 10));

        List<Exception> exceptions = classifierService.classifyExceptions(
                Collections.singletonList(s1),
                Collections.singletonList(s1),
                Collections.emptyList()
        );

        assertEquals(1, exceptions.size());
        assertEquals(ExceptionType.ORPHAN_SETTLEMENT, exceptions.get(0).getType());
        assertEquals("SET_999", exceptions.get(0).getSettlementId());
    }
}
