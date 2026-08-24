package com.anushka.reconagent.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "match_results")
public class MatchResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "settlement_id", nullable = false)
    private String settlementId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "match_result_order_ids", joinColumns = @JoinColumn(name = "match_result_id"))
    @Column(name = "order_id")
    private List<String> matchedOrderIds = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MatchStatus status;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "reason", length = 1000)
    private String reason;

    public MatchResult() {}

    public MatchResult(String settlementId, List<String> matchedOrderIds, MatchStatus status, Double confidence, String reason) {
        this.settlementId = settlementId;
        this.matchedOrderIds = matchedOrderIds != null ? matchedOrderIds : new ArrayList<>();
        this.status = status;
        this.confidence = confidence;
        this.reason = reason;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSettlementId() { return settlementId; }
    public void setSettlementId(String settlementId) { this.settlementId = settlementId; }

    public List<String> getMatchedOrderIds() { return matchedOrderIds; }
    public void setMatchedOrderIds(List<String> matchedOrderIds) { this.matchedOrderIds = matchedOrderIds; }

    public MatchStatus getStatus() { return status; }
    public void setStatus(MatchStatus status) { this.status = status; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
