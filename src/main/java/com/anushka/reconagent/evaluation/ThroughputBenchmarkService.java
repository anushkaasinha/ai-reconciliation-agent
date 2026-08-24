package com.anushka.reconagent.evaluation;

import com.anushka.reconagent.evaluation.dto.ThroughputBenchmarkDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ThroughputBenchmarkService {

    private long recordsProcessed = 0;
    private long totalTimeMs = 0;
    private long llmCallCount = 0;
    private long totalLlmLatencyMs = 0;

    public synchronized void recordRun(long recordsProcessed, long totalTimeMs, long llmCallCount, long totalLlmLatencyMs) {
        this.recordsProcessed = recordsProcessed;
        this.totalTimeMs = totalTimeMs;
        this.llmCallCount = llmCallCount;
        this.totalLlmLatencyMs = totalLlmLatencyMs;
    }

    public ThroughputBenchmarkDto getBenchmark() {
        double totalTimeSec = totalTimeMs > 0 ? (double) totalTimeMs / 1000.0 : 0.001;
        double throughput = recordsProcessed > 0 ? (double) recordsProcessed / totalTimeSec : 0.0;
        double llmPercent = recordsProcessed > 0 ? ((double) llmCallCount / recordsProcessed) * 100.0 : 0.0;
        double avgLlmLatency = llmCallCount > 0 ? (double) totalLlmLatencyMs / llmCallCount : 0.0;

        totalTimeSec = BigDecimal.valueOf(totalTimeSec).setScale(3, RoundingMode.HALF_UP).doubleValue();
        throughput = BigDecimal.valueOf(throughput).setScale(1, RoundingMode.HALF_UP).doubleValue();
        llmPercent = BigDecimal.valueOf(llmPercent).setScale(1, RoundingMode.HALF_UP).doubleValue();
        avgLlmLatency = BigDecimal.valueOf(avgLlmLatency).setScale(1, RoundingMode.HALF_UP).doubleValue();

        return new ThroughputBenchmarkDto(recordsProcessed, totalTimeSec, throughput, llmCallCount, llmPercent, avgLlmLatency);
    }
}
