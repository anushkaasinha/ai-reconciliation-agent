package com.anushka.reconagent.reasoning;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.domain.Exception;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;

class LlmReasoningServiceTest {

    private LlmReasoningService reasoningService;

    @BeforeEach
    void setUp() {
        RestClient restClient = Mockito.mock(RestClient.class);
        PromptTemplateBuilder promptBuilder = new PromptTemplateBuilder();
        AuditTrailService auditTrailService = Mockito.mock(AuditTrailService.class);
        Mockito.doNothing().when(auditTrailService).recordStage(anyString(), anyString(), anyString(), anyString());
        ObjectMapper objectMapper = new ObjectMapper();

        reasoningService = new LlmReasoningService(restClient, promptBuilder, auditTrailService, objectMapper);
    }

    @Test
    void testReasonAndResolveSplitSettlement() {
        SettlementRecord settlement = new SettlementRecord("SET_4521", "UTR_100", TransactionType.PAYMENT,
                new BigDecimal("9998.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("9998.00"), LocalDate.of(2026, 8, 10));

        LedgerRecord l1 = new LedgerRecord("ORD_1042", "pay_a", "Alice", new BigDecimal("5000.00"), LocalDate.of(2026, 8, 9));
        LedgerRecord l2 = new LedgerRecord("ORD_1043", "pay_b", "Bob", new BigDecimal("4999.00"), LocalDate.of(2026, 8, 9));

        Exception exception = new Exception("EX-009", "SET_4521", ExceptionType.SPLIT_SETTLEMENT,
                Arrays.asList("ORD_1042", "ORD_1043"), false, null);

        MatchResult result = reasoningService.reasonAndResolve(exception, settlement, Arrays.asList(l1, l2));

        assertNotNull(result);
        assertEquals(MatchStatus.AI_RESOLVED, result.getStatus());
        assertEquals("SET_4521", result.getSettlementId());
        assertEquals(2, result.getMatchedOrderIds().size());
        assertTrue(result.getConfidence() >= 0.90);
        assertTrue(exception.isResolved());
    }

    @Test
    void testReasonAndResolveNoCandidates() {
        SettlementRecord settlement = new SettlementRecord("SET_999", "UTR_999", TransactionType.PAYMENT,
                new BigDecimal("100.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("100.00"), LocalDate.of(2026, 8, 10));

        Exception exception = new Exception("EX-010", "SET_999", ExceptionType.ORPHAN_SETTLEMENT,
                Collections.emptyList(), false, null);

        MatchResult result = reasoningService.reasonAndResolve(exception, settlement, Collections.emptyList());

        assertNotNull(result);
        assertEquals(MatchStatus.UNRESOLVED, result.getStatus());
        assertFalse(exception.isResolved());
    }
}
