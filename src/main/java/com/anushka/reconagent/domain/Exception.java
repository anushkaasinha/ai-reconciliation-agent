package com.anushka.reconagent.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reconciliation_exceptions")
public class Exception {

    @Id
    private String exceptionCode;

    private String settlementId;

    @Enumerated(EnumType.STRING)
    private ExceptionType type;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> candidateOrderIds = new ArrayList<>();

    private boolean resolved;

    @Column(length = 2000)
    private String llmDecision;

    public Exception() {}

    public Exception(String exceptionCode, String settlementId, ExceptionType type) {
        this.exceptionCode = exceptionCode;
        this.settlementId = settlementId;
        this.type = type;
        this.candidateOrderIds = new ArrayList<>();
        this.resolved = false;
    }

    public Exception(String exceptionCode, String settlementId, ExceptionType type, List<String> candidateOrderIds, boolean resolved, String llmDecision) {
        this.exceptionCode = exceptionCode;
        this.settlementId = settlementId;
        this.type = type;
        this.candidateOrderIds = candidateOrderIds != null ? candidateOrderIds : new ArrayList<>();
        this.resolved = resolved;
        this.llmDecision = llmDecision;
    }

    public String getExceptionCode() { return exceptionCode; }
    public void setExceptionCode(String exceptionCode) { this.exceptionCode = exceptionCode; }

    public String getSettlementId() { return settlementId; }
    public void setSettlementId(String settlementId) { this.settlementId = settlementId; }

    public ExceptionType getType() { return type; }
    public void setType(ExceptionType type) { this.type = type; }

    public List<String> getCandidateOrderIds() { return candidateOrderIds; }
    public void setCandidateOrderIds(List<String> candidateOrderIds) { this.candidateOrderIds = candidateOrderIds; }

    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }

    public String getLlmDecision() { return llmDecision; }
    public void setLlmDecision(String llmDecision) { this.llmDecision = llmDecision; }

    public ExceptionType getPossibleCause() { return type; }
}
