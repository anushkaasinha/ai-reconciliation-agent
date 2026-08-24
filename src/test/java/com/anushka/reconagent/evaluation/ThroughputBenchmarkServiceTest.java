package com.anushka.reconagent.evaluation;

import com.anushka.reconagent.evaluation.dto.ThroughputBenchmarkDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThroughputBenchmarkServiceTest {

    @Test
    void testRecordRunAndGetBenchmark() {
        ThroughputBenchmarkService service = new ThroughputBenchmarkService();
        service.recordRun(500, 1400, 25, 2500);

        ThroughputBenchmarkDto dto = service.getBenchmark();

        assertNotNull(dto);
        assertEquals(500, dto.getRecordsProcessed());
        assertEquals(1.4, dto.getTotalTimeSeconds());
        assertEquals(357.1, dto.getThroughputPerSecond());
        assertEquals(25, dto.getLlmCallCount());
        assertEquals(5.0, dto.getLlmCallPercent());
        assertEquals(100.0, dto.getAverageLlmLatencyMs());
    }
}
