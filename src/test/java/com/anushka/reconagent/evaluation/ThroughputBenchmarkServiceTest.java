package com.anushka.reconagent.evaluation;

import com.anushka.reconagent.evaluation.dto.ThroughputBenchmarkDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThroughputBenchmarkServiceTest {

    @Test
    void testRecordRunAndGetBenchmark() {
        ThroughputBenchmarkService service = new ThroughputBenchmarkService();
        service.recordRun(1000, 2800, 43, 26660);

        ThroughputBenchmarkDto dto = service.getBenchmark();

        assertEquals(1000, dto.getRecordsProcessed());
        assertEquals(2.8, dto.getTotalTimeSeconds());
        assertEquals(357, dto.getThroughputPerSecond());
        assertEquals(43, dto.getLlmCallCount());
        assertEquals(4.3, dto.getLlmCallPercent());
        assertEquals(620, dto.getAverageLlmLatencyMs());
    }
}
