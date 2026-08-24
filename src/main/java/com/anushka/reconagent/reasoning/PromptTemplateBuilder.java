package com.anushka.reconagent.reasoning;

import com.anushka.reconagent.reasoning.dto.LlmReasoningRequest;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class PromptTemplateBuilder {

    public String buildPrompt(LlmReasoningRequest request, boolean isRetry) {
        String candidatesList = request.getCandidates() == null || request.getCandidates().isEmpty()
                ? "  (No candidates available)"
                : request.getCandidates().stream()
                .map(c -> String.format("  - Order ID: %s | Amount: ₹%s | Date: %s", c.getOrderId(), c.getAmount(), c.getDate()))
                .collect(Collectors.joining("\n"));

        StringBuilder sb = new StringBuilder();
        sb.append("You are an AI Reconciliation Agent analyzing a financial settlement discrepancy.\n\n");
        sb.append(String.format("Exception Code: %s\n", request.getExceptionCode()));
        sb.append(String.format("Exception Type: %s\n", request.getExceptionType()));
        sb.append(String.format("Settlement ID: %s | Amount: ₹%s | Date: %s\n",
                request.getSettlement().getSettlementId(),
                request.getSettlement().getAmount(),
                request.getSettlement().getDate()));
        sb.append("\nCandidates Shortlist:\n");
        sb.append(candidatesList).append("\n\n");

        sb.append("Determine whether these candidates correspond to this settlement (individually or combined for split settlements).\n");
        sb.append("Consider fee/tax rounding offsets (e.g. ₹1-2 rounding differences, tax variations).\n\n");

        if (isRetry) {
            sb.append("CRITICAL: Your previous response was malformed. You MUST return ONLY a valid JSON object strictly matching this schema with NO markdown code block wrappers, NO comments, and NO extra text:\n");
        } else {
            sb.append("Respond ONLY with a JSON object matching this exact schema, with no preamble or extra prose:\n");
        }

        sb.append("{\n");
        sb.append("  \"decision\": \"LIKELY_MATCH\" | \"NO_MATCH\" | \"UNCERTAIN\",\n");
        sb.append("  \"confidence\": <float 0.0 to 1.0>,\n");
        sb.append("  \"matched_records\": [\"<order_id_1>\", \"<order_id_2>\"],\n");
        sb.append("  \"reason\": \"<one clear sentence explanation>\"\n");
        sb.append("}\n");

        return sb.toString();
    }
}
