package com.anushka.reconagent.report.dto;

public class ReconciliationSummaryDto {

    private long totalRecords;
    private long matched;
    private long aiResolved;
    private long exceptions;
    private double matchRatePercent;

    public ReconciliationSummaryDto() {}

    public ReconciliationSummaryDto(long totalRecords, long matched, long aiResolved, long exceptions, double matchRatePercent) {
        this.totalRecords = totalRecords;
        this.matched = matched;
        this.aiResolved = aiResolved;
        this.exceptions = exceptions;
        this.matchRatePercent = matchRatePercent;
    }

    public long getTotalRecords() { return totalRecords; }
    public void setTotalRecords(long totalRecords) { this.totalRecords = totalRecords; }

    public long getMatched() { return matched; }
    public void setMatched(long matched) { this.matched = matched; }

    public long getAiResolved() { return aiResolved; }
    public void setAiResolved(long aiResolved) { this.aiResolved = aiResolved; }

    public long getExceptions() { return exceptions; }
    public void setExceptions(long exceptions) { this.exceptions = exceptions; }

    public double getMatchRatePercent() { return matchRatePercent; }
    public void setMatchRatePercent(double matchRatePercent) { this.matchRatePercent = matchRatePercent; }
}
