package com.anushka.reconagent.report.dto;

import java.util.HashMap;
import java.util.Map;

public class ReconciliationSummaryDto {

    private String testScenario;
    private long totalRecords;
    private long matched;
    private long aiResolved;
    private long exceptions;
    private double matchRatePercent;

    private Map<String, Long> summary = new HashMap<>();
    private Map<String, Integer> scenarioBreakdown = new HashMap<>();
    private Map<String, Object> executionMetrics = new HashMap<>();

    public ReconciliationSummaryDto() {}

    public ReconciliationSummaryDto(long totalRecords, long matched, long aiResolved, long exceptions, double matchRatePercent) {
        this.totalRecords = totalRecords;
        this.matched = matched;
        this.aiResolved = aiResolved;
        this.exceptions = exceptions;
        this.matchRatePercent = matchRatePercent;
        buildSummaryMap();
    }

    public ReconciliationSummaryDto(String testScenario, long totalRecords, long matched, long aiResolved, long exceptions,
                                    double matchRatePercent, Map<String, Integer> scenarioBreakdown, Map<String, Object> executionMetrics) {
        this.testScenario = testScenario;
        this.totalRecords = totalRecords;
        this.matched = matched;
        this.aiResolved = aiResolved;
        this.exceptions = exceptions;
        this.matchRatePercent = matchRatePercent;
        this.scenarioBreakdown = scenarioBreakdown;
        this.executionMetrics = executionMetrics;
        buildSummaryMap();
    }

    private void buildSummaryMap() {
        this.summary.put("deterministic", matched);
        this.summary.put("aiResolved", aiResolved);
        this.summary.put("exceptions", exceptions);
    }

    public String getTestScenario() { return testScenario; }
    public void setTestScenario(String testScenario) { this.testScenario = testScenario; }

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

    public Map<String, Long> getSummary() { return summary; }
    public void setSummary(Map<String, Long> summary) { this.summary = summary; }

    public Map<String, Integer> getScenarioBreakdown() { return scenarioBreakdown; }
    public void setScenarioBreakdown(Map<String, Integer> scenarioBreakdown) { this.scenarioBreakdown = scenarioBreakdown; }

    public Map<String, Object> getExecutionMetrics() { return executionMetrics; }
    public void setExecutionMetrics(Map<String, Object> executionMetrics) { this.executionMetrics = executionMetrics; }
}
