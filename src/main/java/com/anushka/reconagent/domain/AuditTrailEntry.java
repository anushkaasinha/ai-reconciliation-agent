package com.anushka.reconagent.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_trail_entries")
public class AuditTrailEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "settlement_id", nullable = false)
    private String settlementId;

    @Column(name = "stage", nullable = false)
    private String stage;

    @Column(name = "outcome", nullable = false)
    private String outcome;

    @Column(name = "detail", length = 2000)
    private String detail;

    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;

    public AuditTrailEntry() {}

    public AuditTrailEntry(String settlementId, String stage, String outcome, String detail, Instant timestamp) {
        this.settlementId = settlementId;
        this.stage = stage;
        this.outcome = outcome;
        this.detail = detail;
        this.timestamp = timestamp != null ? timestamp : Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSettlementId() { return settlementId; }
    public void setSettlementId(String settlementId) { this.settlementId = settlementId; }

    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }

    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
