package com.anushka.reconagent.report.dto;

import java.math.BigDecimal;
import java.util.List;

public class ExceptionDetailDto {

    private String exceptionCode;
    private String settlementId;
    private BigDecimal amount;
    private String settlementDate;
    private String utr;
    private String possibleCause;
    private String decisionPath; // DETERMINISTIC | AI_ASSISTED | UNRESOLVED
    private List<CandidateSummaryDto> candidates;
    private Double aiConfidence;
    private String explanation;
    private boolean resolved;
    private EvidenceDto evidence;

    public ExceptionDetailDto() {}

    public ExceptionDetailDto(String exceptionCode, String settlementId, BigDecimal amount, String settlementDate, String utr,
                              String possibleCause, String decisionPath, List<CandidateSummaryDto> candidates,
                              Double aiConfidence, String explanation, boolean resolved, EvidenceDto evidence) {
        this.exceptionCode = exceptionCode;
        this.settlementId = settlementId;
        this.amount = amount;
        this.settlementDate = settlementDate;
        this.utr = utr;
        this.possibleCause = possibleCause;
        this.decisionPath = decisionPath;
        this.candidates = candidates;
        this.aiConfidence = aiConfidence;
        this.explanation = explanation;
        this.resolved = resolved;
        this.evidence = evidence;
    }

    public String getExceptionCode() { return exceptionCode; }
    public void setExceptionCode(String exceptionCode) { this.exceptionCode = exceptionCode; }

    public String getSettlementId() { return settlementId; }
    public void setSettlementId(String settlementId) { this.settlementId = settlementId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getSettlementDate() { return settlementDate; }
    public void setSettlementDate(String settlementDate) { this.settlementDate = settlementDate; }

    public String getUtr() { return utr; }
    public void setUtr(String utr) { this.utr = utr; }

    public String getPossibleCause() { return possibleCause; }
    public void setPossibleCause(String possibleCause) { this.possibleCause = possibleCause; }

    public String getDecisionPath() { return decisionPath; }
    public void setDecisionPath(String decisionPath) { this.decisionPath = decisionPath; }

    public List<CandidateSummaryDto> getCandidates() { return candidates; }
    public void setCandidates(List<CandidateSummaryDto> candidates) { this.candidates = candidates; }

    public Double getAiConfidence() { return aiConfidence; }
    public void setAiConfidence(Double aiConfidence) { this.aiConfidence = aiConfidence; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }

    public EvidenceDto getEvidence() { return evidence; }
    public void setEvidence(EvidenceDto evidence) { this.evidence = evidence; }

    public static class CandidateSummaryDto {
        private String orderId;
        private String paymentId;
        private BigDecimal amount;
        private String orderDate;
        private BigDecimal amountDiff;

        public CandidateSummaryDto() {}

        public CandidateSummaryDto(String orderId, String paymentId, BigDecimal amount, String orderDate, BigDecimal amountDiff) {
            this.orderId = orderId;
            this.paymentId = paymentId;
            this.amount = amount;
            this.orderDate = orderDate;
            this.amountDiff = amountDiff;
        }

        public String getOrderId() { return orderId; }
        public void setOrderId(String orderId) { this.orderId = orderId; }

        public String getPaymentId() { return paymentId; }
        public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }

        public String getOrderDate() { return orderDate; }
        public void setOrderDate(String orderDate) { this.orderDate = orderDate; }

        public BigDecimal getAmountDiff() { return amountDiff; }
        public void setAmountDiff(BigDecimal amountDiff) { this.amountDiff = amountDiff; }
    }

    public static class EvidenceDto {
        private BigDecimal settlementAmount;
        private BigDecimal totalCandidateAmount;
        private BigDecimal difference;
        private String classification;

        public EvidenceDto() {}

        public EvidenceDto(BigDecimal settlementAmount, BigDecimal totalCandidateAmount, BigDecimal difference, String classification) {
            this.settlementAmount = settlementAmount;
            this.totalCandidateAmount = totalCandidateAmount;
            this.difference = difference;
            this.classification = classification;
        }

        public BigDecimal getSettlementAmount() { return settlementAmount; }
        public void setSettlementAmount(BigDecimal settlementAmount) { this.settlementAmount = settlementAmount; }

        public BigDecimal getTotalCandidateAmount() { return totalCandidateAmount; }
        public void setTotalCandidateAmount(BigDecimal totalCandidateAmount) { this.totalCandidateAmount = totalCandidateAmount; }

        public BigDecimal getDifference() { return difference; }
        public void setDifference(BigDecimal difference) { this.difference = difference; }

        public String getClassification() { return classification; }
        public void setClassification(String classification) { this.classification = classification; }
    }
}
