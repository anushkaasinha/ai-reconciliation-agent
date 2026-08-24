package com.anushka.reconagent.reasoning.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class LlmReasoningResponse {

    @JsonProperty("decision")
    private String decision; // LIKELY_MATCH | NO_MATCH | UNCERTAIN

    @JsonProperty("confidence")
    private Double confidence;

    @JsonProperty("matched_records")
    private List<String> matchedRecords;

    @JsonProperty("reason")
    private String reason;

    public LlmReasoningResponse() {}

    public LlmReasoningResponse(String decision, Double confidence, List<String> matchedRecords, String reason) {
        this.decision = decision;
        this.confidence = confidence;
        this.matchedRecords = matchedRecords;
        this.reason = reason;
    }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public List<String> getMatchedRecords() { return matchedRecords; }
    public void setMatchedRecords(List<String> matchedRecords) { this.matchedRecords = matchedRecords; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
