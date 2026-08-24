package com.anushka.reconagent.scenarios;

import com.anushka.reconagent.domain.DemoScenario;
import com.anushka.reconagent.orchestration.ReconciliationOrchestrator;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OrphanRecordTest {

    @Autowired
    private ReconciliationOrchestrator orchestrator;

    @Test
    void testOrphanRecordScenario() {
        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline(DemoScenario.ORPHAN, true);

        assertNotNull(summary);
        assertEquals(4, summary.getTotalRecords());
        assertEquals(0, summary.getMatched());
        assertEquals(0, summary.getAiResolved());
        assertEquals(4, summary.getExceptions(), "Orphan settlements should remain as unresolved exceptions for human review");
        assertEquals(0.0, summary.getMatchRatePercent());
    }
}
