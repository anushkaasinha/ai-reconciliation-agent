package com.anushka.reconagent.orchestration;

import com.anushka.reconagent.ingestion.SyntheticDataGenerator;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ReconciliationOrchestratorTest {

    @Autowired
    private SyntheticDataGenerator syntheticDataGenerator;

    @Autowired
    private ReconciliationOrchestrator orchestrator;

    @Test
    void testEndToEndReconciliationPipeline() {
        syntheticDataGenerator.generateAndSeedSyntheticData();

        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline();

        assertNotNull(summary);
        assertTrue(summary.getTotalRecords() >= 50, "Total records should be >= 50");
        assertTrue(summary.getMatched() >= 35, "Matched records should be >= 35");
        assertTrue(summary.getAiResolved() >= 4, "AI resolved records should be >= 4");
        assertTrue(summary.getMatchRatePercent() >= 85.0, "Match rate should be >= 85%");
    }
}
