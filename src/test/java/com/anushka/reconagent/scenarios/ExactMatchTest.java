package com.anushka.reconagent.scenarios;

import com.anushka.reconagent.domain.DemoScenario;
import com.anushka.reconagent.orchestration.ReconciliationOrchestrator;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ExactMatchTest {

    @Autowired
    private ReconciliationOrchestrator orchestrator;

    @Test
    void testExactMatchScenario() {
        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline(DemoScenario.EXACT_MATCH, true);

        assertNotNull(summary);
        assertEquals(20, summary.getTotalRecords());
        assertEquals(20, summary.getMatched(), "All 20 exact match records should resolve deterministically");
        assertEquals(0, summary.getAiResolved(), "Exact match scenario requires zero LLM calls");
        assertEquals(0, summary.getExceptions());
        assertEquals(100.0, summary.getMatchRatePercent());
    }
}
