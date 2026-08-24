package com.anushka.reconagent.reasoning.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

public class LlmReasoningRequest {

    @JsonProperty("exception_code")
    private String exceptionCode;

    @JsonProperty("exception_type")
    private String exceptionType;

    @JsonProperty("settlement")
    private SettlementDto settlement;

    @JsonProperty("candidates")
    private List<CandidateDto> candidates;

    public LlmReasoningRequest() {}

    public LlmReasoningRequest(String exceptionCode, String exceptionType, SettlementDto settlement, List<CandidateDto> candidates) {
        this.exceptionCode = exceptionCode;
        this.exceptionType = exceptionType;
        this.settlement = settlement;
        this.candidates = candidates;
    }

    public String getExceptionCode() { return exceptionCode; }
    public void setExceptionCode(String exceptionCode) { this.exceptionCode = exceptionCode; }

    public String getExceptionType() { return exceptionType; }
    public void setExceptionType(String exceptionType) { this.exceptionType = exceptionType; }

    public SettlementDto getSettlement() { return settlement; }
    public void setSettlement(SettlementDto settlement) { this.settlement = settlement; }

    public List<CandidateDto> getCandidates() { return candidates; }
    public void setCandidates(List<CandidateDto> candidates) { this.candidates = candidates; }

    public static class SettlementDto {
        @JsonProperty("settlement_id")
        private String settlementId;

        @JsonProperty("amount")
        private BigDecimal amount;

        @JsonProperty("date")
        private String date;

        public SettlementDto() {}

        public SettlementDto(String settlementId, BigDecimal amount, String date) {
            this.settlementId = settlementId;
            this.amount = amount;
            this.date = date;
        }

        public String getSettlementId() { return settlementId; }
        public void setSettlementId(String settlementId) { this.settlementId = settlementId; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
    }

    public static class CandidateDto {
        @JsonProperty("order_id")
        private String orderId;

        @JsonProperty("amount")
        private BigDecimal amount;

        @JsonProperty("date")
        private String date;

        public CandidateDto() {}

        public CandidateDto(String orderId, BigDecimal amount, String date) {
            this.orderId = orderId;
            this.amount = amount;
            this.date = date;
        }

        public String getOrderId() { return orderId; }
        public void setOrderId(String orderId) { this.orderId = orderId; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
    }
}
