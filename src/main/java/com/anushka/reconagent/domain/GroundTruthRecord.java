package com.anushka.reconagent.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ground_truth_records")
public class GroundTruthRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "settlement_id", nullable = false)
    private String settlementId;

    @Enumerated(EnumType.STRING)
    @Column(name = "ground_truth_type")
    private ExceptionType groundTruthType;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ground_truth_order_ids", joinColumns = @JoinColumn(name = "ground_truth_id"))
    @Column(name = "order_id")
    private List<String> groundTruthOrderIds = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "ground_truth_status")
    private MatchStatus groundTruthStatus;

    public GroundTruthRecord() {}

    public GroundTruthRecord(String settlementId, ExceptionType groundTruthType,
                              List<String> groundTruthOrderIds, MatchStatus groundTruthStatus) {
        this.settlementId = settlementId;
        this.groundTruthType = groundTruthType;
        this.groundTruthOrderIds = groundTruthOrderIds != null ? groundTruthOrderIds : new ArrayList<>();
        this.groundTruthStatus = groundTruthStatus;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSettlementId() { return settlementId; }
    public void setSettlementId(String settlementId) { this.settlementId = settlementId; }

    public ExceptionType getGroundTruthType() { return groundTruthType; }
    public void setGroundTruthType(ExceptionType groundTruthType) { this.groundTruthType = groundTruthType; }

    public List<String> getGroundTruthOrderIds() { return groundTruthOrderIds; }
    public void setGroundTruthOrderIds(List<String> groundTruthOrderIds) { this.groundTruthOrderIds = groundTruthOrderIds; }

    public MatchStatus getGroundTruthStatus() { return groundTruthStatus; }
    public void setGroundTruthStatus(MatchStatus groundTruthStatus) { this.groundTruthStatus = groundTruthStatus; }
}
