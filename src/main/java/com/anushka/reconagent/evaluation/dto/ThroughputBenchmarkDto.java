package com.anushka.reconagent.evaluation.dto;

public class ThroughputBenchmarkDto {

    private long recordsProcessed;
    private double totalTimeSeconds;
    private long throughputPerSecond;
    private long llmCallCount;
    private double llmCallPercent;
    private long averageLlmLatencyMs;

    public ThroughputBenchmarkDto() {}

    public ThroughputBenchmarkDto(long recordsProcessed, double totalTimeSeconds, long throughputPerSecond,
                                  long llmCallCount, double llmCallPercent, long averageLlmLatencyMs) {
        this.recordsProcessed = recordsProcessed;
        this.totalTimeSeconds = totalTimeSeconds;
        this.throughputPerSecond = throughputPerSecond;
        this.llmCallCount = llmCallCount;
        this.llmCallPercent = llmCallPercent;
        this.averageLlmLatencyMs = averageLlmLatencyMs;
    }

    public long getRecordsProcessed() { return recordsProcessed; }
    public void setRecordsProcessed(long recordsProcessed) { this.recordsProcessed = recordsProcessed; }

    public double getTotalTimeSeconds() { return totalTimeSeconds; }
    public void setTotalTimeSeconds(double totalTimeSeconds) { this.totalTimeSeconds = totalTimeSeconds; }

    public long getThroughputPerSecond() { return throughputPerSecond; }
    public void setThroughputPerSecond(long throughputPerSecond) { this.throughputPerSecond = throughputPerSecond; }

    public long getLlmCallCount() { return llmCallCount; }
    public void setLlmCallCount(long llmCallCount) { this.llmCallCount = llmCallCount; }

    public double getLlmCallPercent() { return llmCallPercent; }
    public void setLlmCallPercent(double llmCallPercent) { this.llmCallPercent = llmCallPercent; }

    public long getAverageLlmLatencyMs() { return averageLlmLatencyMs; }
    public void setAverageLlmLatencyMs(long averageLlmLatencyMs) { this.averageLlmLatencyMs = averageLlmLatencyMs; }
}
