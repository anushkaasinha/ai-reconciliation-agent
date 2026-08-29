package com.anushka.reconagent.reasoning;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.repository.HumanFeedbackRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LlmReasoningServiceTest {

    private LlmReasoningService llmReasoningService;

    @BeforeEach
    void setUp() {
        ReconciliationProperties properties = new ReconciliationProperties();
        ObjectMapper objectMapper = new ObjectMapper();
        AuditTrailService auditTrailService = Mockito.mock(AuditTrailService.class);
        HumanFeedbackRepository feedbackRepository = Mockito.mock(HumanFeedbackRepository.class);
        RestClient.Builder builder = RestClient.builder();

        llmReasoningService = new LlmReasoningService(builder, properties, objectMapper, auditTrailService, feedbackRepository);
    }

    @Test
    void testMockReasoningResolution() {
        Exception exception = new Exception("EX_001", "SET_001", ExceptionType.SPLIT_SETTLEMENT);

        SettlementRecord settlement = new SettlementRecord(
                "SET_001", "UTR_001", TransactionType.PAYMENT,
                new BigDecimal("9998.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("9998.00"), LocalDate.now()
        );

        LedgerRecord candidate1 = new LedgerRecord("ORD_001", "pay_001", "Cust 1", new BigDecimal("5000.00"), LocalDate.now());
        LedgerRecord candidate2 = new LedgerRecord("ORD_002", "pay_002", "Cust 2", new BigDecimal("4998.00"), LocalDate.now());

        MatchResult result = llmReasoningService.reasonAndResolve(exception, settlement, List.of(candidate1, candidate2));

        assertNotNull(result);
        assertEquals(MatchStatus.AI_RESOLVED, result.getStatus());
        assertTrue(result.getConfidence() >= 0.9);
        assertEquals(2, result.getMatchedOrderIds().size());
        assertTrue(exception.isResolved());
    }
}
