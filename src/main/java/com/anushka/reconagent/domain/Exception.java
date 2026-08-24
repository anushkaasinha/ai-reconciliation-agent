package com.anushka.reconagent.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "exceptions")
public class Exception {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exception_code", nullable = false, unique = true)
    private String exceptionCode;

    @Column(name = "settlement_id")
    private String settlementId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ExceptionType type;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "exception_candidate_order_ids", joinColumns = @JoinColumn(name = "exception_id"))
    @Column(name = "candidate_order_id")
    private List<String> candidateOrderIds = new ArrayList<>();

    @Column(name = "resolved")
    private boolean resolved;

    @Column(name = "llm_decision", length = 4000)
    private String llmDecision;

    public Exception() {}

    public Exception(String exceptionCode, String settlementId, ExceptionType type,
                     List<String> candidateOrderIds, boolean resolved, String llmDecision) {
        this.exceptionCode = exceptionCode;
        this.settlementId = settlementId;
        this.type = type;
        this.candidateOrderIds = candidateOrderIds != null ? candidateOrderIds : new ArrayList<>();
        this.resolved = resolved;
        this.llmDecision = llmDecision;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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
}
