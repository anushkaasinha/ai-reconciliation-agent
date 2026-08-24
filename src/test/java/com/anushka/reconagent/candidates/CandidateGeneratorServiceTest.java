package com.anushka.reconagent.candidates;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.domain.ExceptionType;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.domain.TransactionType;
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

class CandidateGeneratorServiceTest {

    private CandidateGeneratorService candidateGeneratorService;

    @BeforeEach
    void setUp() {
        AuditTrailService auditTrailService = Mockito.mock(AuditTrailService.class);
        Mockito.doNothing().when(auditTrailService).recordStage(anyString(), anyString(), anyString(), anyString());
        candidateGeneratorService = new CandidateGeneratorService(auditTrailService);
    }

    @Test
    void testCapsAndRanksCandidatesToTop3() {
        SettlementRecord settlement = new SettlementRecord("SET_100", "UTR_100", TransactionType.PAYMENT,
                new BigDecimal("1000.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("1000.00"), LocalDate.of(2026, 8, 10));

        LedgerRecord l1 = new LedgerRecord("ORD_1", "pay_1", "User1", new BigDecimal("1050.00"), LocalDate.of(2026, 8, 10));
        LedgerRecord l2 = new LedgerRecord("ORD_2", "pay_2", "User2", new BigDecimal("1000.50"), LocalDate.of(2026, 8, 10)); // closest amount
        LedgerRecord l3 = new LedgerRecord("ORD_3", "pay_3", "User3", new BigDecimal("1010.00"), LocalDate.of(2026, 8, 10));
        LedgerRecord l4 = new LedgerRecord("ORD_4", "pay_4", "User4", new BigDecimal("1200.00"), LocalDate.of(2026, 8, 10));

        Exception exception = new Exception("EX-001", "SET_100", ExceptionType.ROUNDING_DIFF,
                Arrays.asList("ORD_1", "ORD_2", "ORD_3", "ORD_4"), false, null);

        List<Exception> result = candidateGeneratorService.processCandidateGeneration(
                Collections.singletonList(exception),
                Collections.singletonList(settlement),
                Arrays.asList(l1, l2, l3, l4)
        );

        assertEquals(1, result.size());
        List<String> candidates = result.get(0).getCandidateOrderIds();
        assertEquals(3, candidates.size());
        assertEquals("ORD_2", candidates.get(0)); // closest amount
        assertEquals("ORD_3", candidates.get(1));
        assertEquals("ORD_1", candidates.get(2));
        assertFalse(candidates.contains("ORD_4"));
    }
}
