package com.anushka.reconagent.report.dto;

public class HumanReviewRequestDto {

    private String action; // APPROVE | REJECT
    private String reviewer;
    private String feedback;

    public HumanReviewRequestDto() {}

    public HumanReviewRequestDto(String action, String reviewer, String feedback) {
        this.action = action;
        this.reviewer = reviewer;
        this.feedback = feedback;
    }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getReviewer() { return reviewer; }
    public void setReviewer(String reviewer) { this.reviewer = reviewer; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
}
