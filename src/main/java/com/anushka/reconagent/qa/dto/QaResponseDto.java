package com.anushka.reconagent.qa.dto;

import com.anushka.reconagent.domain.AuditTrailEntry;

import java.util.List;

public class QaResponseDto {

    private String question;
    private String recordId;
    private String status;
    private String answer;
    private Double confidence;
    private List<AuditTrailEntry> auditTrail;

    public QaResponseDto() {}

    public QaResponseDto(String question, String recordId, String status, String answer, Double confidence, List<AuditTrailEntry> auditTrail) {
        this.question = question;
        this.recordId = recordId;
        this.status = status;
        this.answer = answer;
        this.confidence = confidence;
        this.auditTrail = auditTrail;
    }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public List<AuditTrailEntry> getAuditTrail() { return auditTrail; }
    public void setAuditTrail(List<AuditTrailEntry> auditTrail) { this.auditTrail = auditTrail; }
}
