package com.anushka.reconagent.matching;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.matching.rules.AmountDateWindowMatchRule;
import com.anushka.reconagent.matching.rules.ExactReferenceMatchRule;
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
import static org.mockito.Mockito.doNothing;

class DeterministicMatcherServiceTest {

    private DeterministicMatcherService matcherService;

    @BeforeEach
    void setUp() {
        ReconciliationProperties props = new ReconciliationProperties();
        props.setDateWindowDays(3);
        props.setRoundingTolerance(new BigDecimal("1.00"));

        AuditTrailService auditTrailService = Mockito.mock(AuditTrailService.class);
        doNothing().when(auditTrailService).recordStage(anyString(), anyString(), anyString(), anyString());

        ExactReferenceMatchRule refRule = new ExactReferenceMatchRule();
        AmountDateWindowMatchRule amountRule = new AmountDateWindowMatchRule();

        matcherService = new DeterministicMatcherService(props, auditTrailService, refRule, amountRule);
    }

    @Test
    void testExactReferenceMatch() {
        SettlementRecord s1 = new SettlementRecord("SET_101", "UTR_101", TransactionType.PAYMENT,
                new BigDecimal("1000.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("1000.00"), LocalDate.of(2026, 8, 10));

        LedgerRecord l1 = new LedgerRecord("ORD_201", "SET_101", "Alice", new BigDecimal("1000.00"), LocalDate.of(2026, 8, 9));

        DeterministicMatchOutcome outcome = matcherService.process(Collections.singletonList(s1), Collections.singletonList(l1));

        assertEquals(1, outcome.getMatchedResults().size());
        MatchResult result = outcome.getMatchedResults().get(0);
        assertEquals("SET_101", result.getSettlementId());
        assertEquals(MatchStatus.MATCHED, result.getStatus());
        assertEquals("ORD_201", result.getMatchedOrderIds().get(0));
        assertTrue(outcome.getUnmatchedSettlements().isEmpty());
        assertTrue(outcome.getUnmatchedLedger().isEmpty());
    }

    @Test
    void testAmountDateWindowMatch() {
        SettlementRecord s1 = new SettlementRecord("SET_102", "UTR_102", TransactionType.PAYMENT,
                new BigDecimal("500.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("500.00"), LocalDate.of(2026, 8, 10));

        LedgerRecord l1 = new LedgerRecord("ORD_202", "pay_unknown", "Bob", new BigDecimal("500.00"), LocalDate.of(2026, 8, 11));

        DeterministicMatchOutcome outcome = matcherService.process(Collections.singletonList(s1), Collections.singletonList(l1));

        assertEquals(1, outcome.getMatchedResults().size());
        assertEquals("ORD_202", outcome.getMatchedResults().get(0).getMatchedOrderIds().get(0));
    }

    @Test
    void testUnmatchedRecords() {
        SettlementRecord s1 = new SettlementRecord("SET_103", "UTR_103", TransactionType.PAYMENT,
                new BigDecimal("9999.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("9999.00"), LocalDate.of(2026, 8, 10));

        LedgerRecord l1 = new LedgerRecord("ORD_203", "pay_x", "Charlie", new BigDecimal("100.00"), LocalDate.of(2026, 8, 10));

        DeterministicMatchOutcome outcome = matcherService.process(Collections.singletonList(s1), Collections.singletonList(l1));

        assertTrue(outcome.getMatchedResults().isEmpty());
        assertEquals(1, outcome.getUnmatchedSettlements().size());
        assertEquals(1, outcome.getUnmatchedLedger().size());
    }
}
