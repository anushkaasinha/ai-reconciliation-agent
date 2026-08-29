package com.anushka.reconagent.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "human_feedback_memory")
public class HumanFeedbackEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String exceptionCode;

    private String settlementId;

    @Enumerated(EnumType.STRING)
    private ExceptionType exceptionType;

    private String action; // APPROVE | REJECT

    private String reviewer;

    @Column(length = 1000)
    private String reviewerNotes;

    @Column(length = 2000)
    private String candidatePatternSummary;

    private LocalDateTime timestamp;

    public HumanFeedbackEntry() {}

    public HumanFeedbackEntry(String exceptionCode, String settlementId, ExceptionType exceptionType,
                              String action, String reviewer, String reviewerNotes, String candidatePatternSummary) {
        this.exceptionCode = exceptionCode;
        this.settlementId = settlementId;
        this.exceptionType = exceptionType;
        this.action = action;
        this.reviewer = reviewer;
        this.reviewerNotes = reviewerNotes;
        this.candidatePatternSummary = candidatePatternSummary;
        this.timestamp = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getExceptionCode() { return exceptionCode; }
    public void setExceptionCode(String exceptionCode) { this.exceptionCode = exceptionCode; }

    public String getSettlementId() { return settlementId; }
    public void setSettlementId(String settlementId) { this.settlementId = settlementId; }

    public ExceptionType getExceptionType() { return exceptionType; }
    public void setExceptionType(ExceptionType exceptionType) { this.exceptionType = exceptionType; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getReviewer() { return reviewer; }
    public void setReviewer(String reviewer) { this.reviewer = reviewer; }

    public String getReviewerNotes() { return reviewerNotes; }
    public void setReviewerNotes(String reviewerNotes) { this.reviewerNotes = reviewerNotes; }

    public String getCandidatePatternSummary() { return candidatePatternSummary; }
    public void setCandidatePatternSummary(String candidatePatternSummary) { this.candidatePatternSummary = candidatePatternSummary; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
