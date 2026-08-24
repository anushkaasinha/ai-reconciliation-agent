package com.anushka.reconagent.evaluation.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ThroughputBenchmarkDto {

    private long recordsProcessed;
    private double totalTimeSeconds;
    private double throughputPerSecond;
    private long llmCallCount;
    private double llmCallPercent;
    private double averageLlmLatencyMs;

    public ThroughputBenchmarkDto() {}

    public ThroughputBenchmarkDto(long recordsProcessed, double totalTimeSeconds, double throughputPerSecond,
                                  long llmCallCount, double llmCallPercent, double averageLlmLatencyMs) {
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

    public double getThroughputPerSecond() { return throughputPerSecond; }
    public void setThroughputPerSecond(double throughputPerSecond) { this.throughputPerSecond = throughputPerSecond; }

    public long getLlmCallCount() { return llmCallCount; }
    public void setLlmCallCount(long llmCallCount) { this.llmCallCount = llmCallCount; }

    public double getLlmCallPercent() { return llmCallPercent; }
    public void setLlmCallPercent(double llmCallPercent) { this.llmCallPercent = llmCallPercent; }

    public double getAverageLlmLatencyMs() { return averageLlmLatencyMs; }
    public void setAverageLlmLatencyMs(double averageLlmLatencyMs) { this.averageLlmLatencyMs = averageLlmLatencyMs; }
}
