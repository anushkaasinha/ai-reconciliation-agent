package com.anushka.reconagent.scenarios;

import com.anushka.reconagent.domain.DemoScenario;
import com.anushka.reconagent.orchestration.ReconciliationOrchestrator;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SplitSettlementTest {

    @Autowired
    private ReconciliationOrchestrator orchestrator;

    @Test
    void testSplitSettlementScenario() {
        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline(DemoScenario.SPLIT_SETTLEMENT, true);

        assertNotNull(summary);
        assertEquals(8, summary.getTotalRecords());
        assertEquals(8, summary.getAiResolved(), "Split settlements should be detected via subset-sum and AI resolved");
        assertEquals(100.0, summary.getMatchRatePercent());
    }
}
