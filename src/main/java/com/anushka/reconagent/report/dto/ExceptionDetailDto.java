package com.anushka.reconagent.report.dto;

import java.math.BigDecimal;
import java.util.List;

public class ExceptionDetailDto {

    private String exceptionCode;
    private String settlementId;
    private BigDecimal amount;
    private String possibleCause;
    private List<CandidateSummaryDto> candidates;
    private Double aiConfidence;
    private String explanation;
    private boolean resolved;

    public ExceptionDetailDto() {}

    public ExceptionDetailDto(String exceptionCode, String settlementId, BigDecimal amount,
                              String possibleCause, List<CandidateSummaryDto> candidates,
                              Double aiConfidence, String explanation, boolean resolved) {
        this.exceptionCode = exceptionCode;
        this.settlementId = settlementId;
        this.amount = amount;
        this.possibleCause = possibleCause;
        this.candidates = candidates;
        this.aiConfidence = aiConfidence;
        this.explanation = explanation;
        this.resolved = resolved;
    }

    public String getExceptionCode() { return exceptionCode; }
    public void setExceptionCode(String exceptionCode) { this.exceptionCode = exceptionCode; }

    public String getSettlementId() { return settlementId; }
    public void setSettlementId(String settlementId) { this.settlementId = settlementId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPossibleCause() { return possibleCause; }
    public void setPossibleCause(String possibleCause) { this.possibleCause = possibleCause; }

    public List<CandidateSummaryDto> getCandidates() { return candidates; }
    public void setCandidates(List<CandidateSummaryDto> candidates) { this.candidates = candidates; }

    public Double getAiConfidence() { return aiConfidence; }
    public void setAiConfidence(Double aiConfidence) { this.aiConfidence = aiConfidence; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }

    public static class CandidateSummaryDto {
        private String orderId;
        private BigDecimal amount;

        public CandidateSummaryDto() {}

        public CandidateSummaryDto(String orderId, BigDecimal amount) {
            this.orderId = orderId;
            this.amount = amount;
        }

        public String getOrderId() { return orderId; }
        public void setOrderId(String orderId) { this.orderId = orderId; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
    }
}
