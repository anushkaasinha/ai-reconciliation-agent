package com.anushka.reconagent.evaluation;

import com.anushka.reconagent.evaluation.dto.ThroughputBenchmarkDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ThroughputBenchmarkService {

    private final AtomicLong lastRecordsProcessed = new AtomicLong(0);
    private final AtomicLong lastTotalTimeMs = new AtomicLong(0);
    private final AtomicLong lastLlmCallCount = new AtomicLong(0);
    private final AtomicLong lastTotalLlmLatencyMs = new AtomicLong(0);

    public void recordRun(long recordsProcessed, long totalTimeMs, long llmCallCount, long totalLlmLatencyMs) {
        this.lastRecordsProcessed.set(recordsProcessed);
        this.lastTotalTimeMs.set(totalTimeMs);
        this.lastLlmCallCount.set(llmCallCount);
        this.lastTotalLlmLatencyMs.set(totalLlmLatencyMs);
    }

    public ThroughputBenchmarkDto getBenchmark() {
        long records = lastRecordsProcessed.get();
        long timeMs = lastTotalTimeMs.get();
        long llmCalls = lastLlmCallCount.get();
        long llmLatencyMs = lastTotalLlmLatencyMs.get();

        double totalTimeSec = timeMs > 0 ? (double) timeMs / 1000.0 : 0.0;
        totalTimeSec = BigDecimal.valueOf(totalTimeSec).setScale(2, RoundingMode.HALF_UP).doubleValue();

        long throughput = totalTimeSec > 0 ? Math.round(records / totalTimeSec) : records;

        double llmPercent = records > 0 ? ((double) llmCalls / records) * 100.0 : 0.0;
        llmPercent = BigDecimal.valueOf(llmPercent).setScale(1, RoundingMode.HALF_UP).doubleValue();

        long avgLlmLatency = llmCalls > 0 ? Math.round((double) llmLatencyMs / llmCalls) : 0;

        return new ThroughputBenchmarkDto(records, totalTimeSec, throughput, llmCalls, llmPercent, avgLlmLatency);
    }
}
