package com.anushka.reconagent.scenarios;

import com.anushka.reconagent.domain.DemoScenario;
import com.anushka.reconagent.orchestration.ReconciliationOrchestrator;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FeeTaxMismatchTest {

    @Autowired
    private ReconciliationOrchestrator orchestrator;

    @Test
    void testFeeTaxMismatchScenario() {
        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline(DemoScenario.FEE_TAX_MISMATCH, true);

        assertNotNull(summary);
        assertEquals(10, summary.getTotalRecords());
        assertEquals(10, summary.getAiResolved(), "Fee/tax mismatch records should be classified and AI resolved");
        assertEquals(100.0, summary.getMatchRatePercent());
    }
}
