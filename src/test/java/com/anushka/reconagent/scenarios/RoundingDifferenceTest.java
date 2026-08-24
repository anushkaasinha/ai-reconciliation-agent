package com.anushka.reconagent.scenarios;

import com.anushka.reconagent.domain.DemoScenario;
import com.anushka.reconagent.orchestration.ReconciliationOrchestrator;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RoundingDifferenceTest {

    @Autowired
    private ReconciliationOrchestrator orchestrator;

    @Test
    void testRoundingDifferenceScenario() {
        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline(DemoScenario.ROUNDING, true);

        assertNotNull(summary);
        assertEquals(5, summary.getTotalRecords());
        assertTrue(summary.getMatched() + summary.getAiResolved() == 5, "Rounding records should all be reconciled");
        assertEquals(100.0, summary.getMatchRatePercent());
    }
}
