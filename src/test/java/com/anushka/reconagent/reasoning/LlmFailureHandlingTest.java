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

import static org.junit.jupiter.api.Assertions.*;

class LlmFailureHandlingTest {

    private LlmReasoningService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        ReconciliationProperties props = new ReconciliationProperties();
        props.getAnthropic().setApiKey("real-key-for-test");
        ObjectMapper objectMapper = new ObjectMapper();
        AuditTrailService auditService = Mockito.mock(AuditTrailService.class);
        HumanFeedbackRepository feedbackRepository = Mockito.mock(HumanFeedbackRepository.class);

        service = new LlmReasoningService(builder, props, objectMapper, auditService, feedbackRepository);
    }

    @Test
    void testParseAndValidateValidJson() {
        String json = "{\"content\":[{\"text\":\"{\\\"decision\\\":\\\"MATCHED\\\",\\\"selectedCandidates\\\":[\\\"ORD_100\\\"],\\\"confidence\\\":0.95,\\\"reason\\\":\\\"Valid split match\\\"}\"}]}";
        LlmReasoningService.LlmResponse response = service.parseAndValidateLlmResponse(json);

        assertNotNull(response);
        assertEquals("MATCHED", response.getDecision());
        assertEquals(0.95, response.getConfidence());
        assertEquals(1, response.getSelectedCandidates().size());
        assertEquals("ORD_100", response.getSelectedCandidates().get(0));
    }

    @Test
    void testMalformedJsonReturnsNull() {
        String malformed = "This is not valid JSON string at all";
        LlmReasoningService.LlmResponse response = service.parseAndValidateLlmResponse(malformed);
        assertNull(response, "Malformed response should return null instead of throwing an unhandled exception");
    }

    @Test
    void testLowConfidenceEscalationToHumanReview() {
        SettlementRecord settlement = new SettlementRecord("SET_TEST", "UTR_1", TransactionType.PAYMENT, new BigDecimal("1000"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("1000"), LocalDate.now());
        Exception ex = new Exception("EX_TEST", "SET_TEST", ExceptionType.FEE_TAX_MISMATCH);
        ex.setCandidateOrderIds(Collections.singletonList("ORD_TEST"));

        MatchResult result = service.reasonAndResolve(ex, settlement, Collections.emptyList());

        assertNotNull(result);
        assertEquals(MatchStatus.UNRESOLVED, result.getStatus());
        assertFalse(ex.isResolved());
    }
}
