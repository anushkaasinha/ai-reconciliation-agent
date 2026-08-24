package com.anushka.reconagent.scenarios;

import com.anushka.reconagent.domain.DemoScenario;
import com.anushka.reconagent.orchestration.ReconciliationOrchestrator;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AmbiguousAIMatchTest {

    @Autowired
    private ReconciliationOrchestrator orchestrator;

    @Test
    void testAmbiguousAIMatchScenario() {
        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline(DemoScenario.AMBIGUOUS_AI, true);

        assertNotNull(summary);
        assertEquals(3, summary.getTotalRecords());
        assertEquals(3, summary.getAiResolved(), "Ambiguous candidates should be capped and LLM-resolved");
        assertEquals(100.0, summary.getMatchRatePercent());
    }
}
