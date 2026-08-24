package com.anushka.reconagent.scenarios;

import com.anushka.reconagent.domain.DemoScenario;
import com.anushka.reconagent.orchestration.ReconciliationOrchestrator;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DuplicateDetectionTest {

    @Autowired
    private ReconciliationOrchestrator orchestrator;

    @Test
    void testDuplicateDetectionScenario() {
        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline(DemoScenario.DUPLICATE, true);

        assertNotNull(summary);
        assertEquals(10, summary.getTotalRecords()); // 5 pairs = 10 duplicate settlements
        assertTrue(summary.getAiResolved() > 0 || summary.getMatched() > 0);
    }
}
