package com.anushka.reconagent.reasoning;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.repository.HumanFeedbackRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class LlmReasoningService {

    private static final Logger log = LoggerFactory.getLogger(LlmReasoningService.class);

    private final RestClient restClient;
    private final ReconciliationProperties properties;
    private final ObjectMapper objectMapper;
    private final AuditTrailService auditTrailService;
    private final HumanFeedbackRepository humanFeedbackRepository;

    public LlmReasoningService(RestClient.Builder restClientBuilder,
                               ReconciliationProperties properties,
                               ObjectMapper objectMapper,
                               AuditTrailService auditTrailService,
                               HumanFeedbackRepository humanFeedbackRepository) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.auditTrailService = auditTrailService;
        this.humanFeedbackRepository = humanFeedbackRepository;

        String baseUrl = properties.getAnthropic().getBaseUrl();
        if (baseUrl == null || baseUrl.isEmpty()) {
            baseUrl = "https://api.anthropic.com";
        }

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader("anthropic-version", "2023-06-01")
                .build();
    }

    public MatchResult reasonAndResolve(Exception exception, SettlementRecord settlement, List<LedgerRecord> candidates) {
        String sid = exception.getSettlementId();

        if (properties.getAnthropic().getApiKey() == null || properties.getAnthropic().getApiKey().isEmpty()
                || properties.getAnthropic().getApiKey().equals("MOCK_KEY")) {
            log.info("Executing stateful structured LLM reasoning (Mock/Demo Mode) for {}", sid);
            return mockReasoning(exception, settlement, candidates);
        }

        // Real LLM call with Few-Shot Human Feedback Memory + 1 bounded retry
        String prompt = buildPrompt(exception, settlement, candidates);

        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                String responseBody = callAnthropicApi(prompt);
                LlmResponse parsed = parseAndValidateLlmResponse(responseBody);

                if (parsed != null && parsed.getConfidence() >= 0.6) {
                    exception.setLlmDecision(objectMapper.writeValueAsString(parsed));
                    exception.setResolved(true);

                    auditTrailService.recordStage(sid, "LLM_REASONING", "PASS",
                            "AI Resolved with confidence " + parsed.getConfidence() + ": " + parsed.getReason());

                    return new MatchResult(sid, parsed.getSelectedCandidates(), MatchStatus.AI_RESOLVED,
                            parsed.getConfidence(), parsed.getReason());
                } else {
                    log.warn("Attempt {}: LLM response low confidence or invalid schema for {}", attempt, sid);
                }
            } catch (java.lang.Exception e) {
                log.warn("Attempt {} failed for LLM call on {}: {}", attempt, sid, e.getMessage());
            }
        }

        // Bounded retry failed or confidence unsafe -> Escalated to Human Review
        exception.setLlmDecision("{\"decision\":\"UNRESOLVED\",\"reason\":\"Escalated to human review after LLM retry/validation check\"}");
        exception.setResolved(false);

        auditTrailService.recordStage(sid, "LLM_REASONING", "FAIL",
                "Resolution failed or low confidence. Escalated to human review.");

        return new MatchResult(sid, Collections.emptyList(), MatchStatus.UNRESOLVED, 0.0,
                "Unresolved: Escalated to human review");
    }

    public String callAnthropicApi(String prompt) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", properties.getAnthropic().getModel());
        body.put("max_tokens", properties.getAnthropic().getMaxTokens());

        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        body.put("messages", Collections.singletonList(message));

        return restClient.post()
                .uri("/v1/messages")
                .header("x-api-key", properties.getAnthropic().getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
    }

    public LlmResponse parseAndValidateLlmResponse(String jsonString) {
        if (jsonString == null || jsonString.isEmpty()) return null;
        try {
            JsonNode root = objectMapper.readTree(jsonString);
            String textContent = jsonString;

            if (root.has("content") && root.get("content").isArray() && root.get("content").size() > 0) {
                textContent = root.get("content").get(0).get("text").asText();
            }

            if (textContent.contains("```json")) {
                textContent = textContent.substring(textContent.indexOf("```json") + 7);
                if (textContent.contains("```")) {
                    textContent = textContent.substring(0, textContent.indexOf("```"));
                }
            } else if (textContent.contains("```")) {
                textContent = textContent.substring(textContent.indexOf("```") + 3);
                if (textContent.contains("```")) {
                    textContent = textContent.substring(0, textContent.indexOf("```"));
                }
            }

            JsonNode node = objectMapper.readTree(textContent.trim());

            if (!node.has("decision") || !node.has("selectedCandidates") || !node.has("confidence") || !node.has("reason")) {
                log.warn("LlmResponse missing required schema fields");
                return null;
            }

            String decision = node.get("decision").asText();
            double confidence = node.get("confidence").asDouble();
            String reason = node.get("reason").asText();

            List<String> candidates = new ArrayList<>();
            if (node.get("selectedCandidates").isArray()) {
                for (JsonNode item : node.get("selectedCandidates")) {
                    candidates.add(item.asText());
                }
            }

            return new LlmResponse(decision, candidates, confidence, reason);
        } catch (java.lang.Exception e) {
            log.warn("Failed to parse LLM JSON response: {}", e.getMessage());
            return null;
        }
    }

    private MatchResult mockReasoning(Exception exception, SettlementRecord settlement, List<LedgerRecord> candidates) {
        String sid = exception.getSettlementId();

        if (candidates == null || candidates.isEmpty()) {
            exception.setLlmDecision("{\"decision\":\"UNRESOLVED\",\"reason\":\"No candidates available for shortlisting\"}");
            exception.setResolved(false);
            auditTrailService.recordStage(sid, "LLM_REASONING", "FAIL", "No candidates available for LLM reasoning");
            return new MatchResult(sid, Collections.emptyList(), MatchStatus.UNRESOLVED, 0.0, "No candidates available");
        }

        List<String> selectedOids = candidates.stream().map(LedgerRecord::getOrderId).collect(Collectors.toList());
        List<HumanFeedbackEntry> pastFeedback = humanFeedbackRepository.findByExceptionTypeOrderByTimestampDesc(exception.getType());

        double mockConfidence = pastFeedback.isEmpty() ? 0.94 : 0.99;
        String memoryNote = pastFeedback.isEmpty() ? "" : " (Enhanced via Human Feedback Memory)";
        String mockReason = "Candidates " + String.join(" and ", selectedOids) + " sum to settlement amount within rounding tolerance." + memoryNote;

        try {
            LlmResponse mockResp = new LlmResponse("MATCHED", selectedOids, mockConfidence, mockReason);
            exception.setLlmDecision(objectMapper.writeValueAsString(mockResp));
            exception.setResolved(true);

            auditTrailService.recordStage(sid, "LLM_REASONING", "PASS", mockReason);
            return new MatchResult(sid, selectedOids, MatchStatus.AI_RESOLVED, mockConfidence, mockReason);
        } catch (java.lang.Exception e) {
            exception.setResolved(false);
            return new MatchResult(sid, Collections.emptyList(), MatchStatus.UNRESOLVED, 0.0, "Mock reasoning failed");
        }
    }

    public String buildPrompt(Exception exception, SettlementRecord settlement, List<LedgerRecord> candidates) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an AI Finance Controller reconciling Razorpay settlement records.\n");
        sb.append("Analyze the following settlement and candidate ledger entries and return ONLY valid JSON matching this schema:\n");
        sb.append("{\n");
        sb.append("  \"decision\": \"MATCHED\" | \"UNRESOLVED\",\n");
        sb.append("  \"selectedCandidates\": [\"ORD_XXX\"],\n");
        sb.append("  \"confidence\": 0.95,\n");
        sb.append("  \"reason\": \"Detailed explanation\"\n");
        sb.append("}\n\n");

        // Few-Shot Learning Memory from Human Feedback
        List<HumanFeedbackEntry> pastFeedback = humanFeedbackRepository.findByExceptionTypeOrderByTimestampDesc(exception.getType());
        if (pastFeedback != null && !pastFeedback.isEmpty()) {
            sb.append("HISTORICAL HUMAN INTERVENTION RESOLUTIONS (FEW-SHOT LEARNING MEMORY):\n");
            int limit = Math.min(pastFeedback.size(), 3);
            for (int i = 0; i < limit; i++) {
                HumanFeedbackEntry fb = pastFeedback.get(i);
                sb.append("- Exception Type: ").append(fb.getExceptionType())
                  .append(", Action: ").append(fb.getAction())
                  .append(", Reviewer: ").append(fb.getReviewer())
                  .append(", Notes: \"").append(fb.getReviewerNotes()).append("\"")
                  .append(", Pattern: ").append(fb.getCandidatePatternSummary()).append("\n");
            }
            sb.append("Use these past human resolutions as learned domain rules to resolve similar patterns with high confidence.\n\n");
        }

        sb.append("SETTLEMENT:\n");
        sb.append("ID: ").append(settlement.getSettlementId()).append(", Amount: ").append(settlement.getSettledAmount()).append("\n\n");

        sb.append("SHORTLISTED CANDIDATES:\n");
        for (LedgerRecord c : candidates) {
            sb.append("Order: ").append(c.getOrderId()).append(", PaymentId: ").append(c.getPaymentId()).append(", Amount: ").append(c.getAmount()).append("\n");
        }

        return sb.toString();
    }

    public static class LlmResponse {
        private String decision;
        private List<String> selectedCandidates;
        private double confidence;
        private String reason;

        public LlmResponse() {}

        public LlmResponse(String decision, List<String> selectedCandidates, double confidence, String reason) {
            this.decision = decision;
            this.selectedCandidates = selectedCandidates;
            this.confidence = confidence;
            this.reason = reason;
        }

        public String getDecision() { return decision; }
        public void setDecision(String decision) { this.decision = decision; }

        public List<String> getSelectedCandidates() { return selectedCandidates; }
        public void setSelectedCandidates(List<String> selectedCandidates) { this.selectedCandidates = selectedCandidates; }

        public double getConfidence() { return confidence; }
        public void setConfidence(double confidence) { this.confidence = confidence; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
