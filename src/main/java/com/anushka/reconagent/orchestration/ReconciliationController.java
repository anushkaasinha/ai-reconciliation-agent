package com.anushka.reconagent.orchestration;

import com.anushka.reconagent.ingestion.SyntheticDataGenerator;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reconcile")
@Tag(name = "Reconciliation", description = "Endpoints for executing the reconciliation pipeline")
public class ReconciliationController {

    private final ReconciliationOrchestrator orchestrator;
    private final SyntheticDataGenerator syntheticDataGenerator;

    public ReconciliationController(ReconciliationOrchestrator orchestrator,
                                    SyntheticDataGenerator syntheticDataGenerator) {
        this.orchestrator = orchestrator;
        this.syntheticDataGenerator = syntheticDataGenerator;
    }

    @PostMapping("/run")
    @Operation(summary = "Execute reconciliation pipeline end-to-end (Phases 1 -> 5)")
    public ResponseEntity<ReconciliationSummaryDto> runPipeline() {
        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline();
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/seed")
    @Operation(summary = "Generate synthetic dataset (60+ records) and execute reconciliation pipeline")
    public ResponseEntity<ReconciliationSummaryDto> seedAndRun() {
        syntheticDataGenerator.generateAndSeedSyntheticData();
        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline();
        return ResponseEntity.ok(summary);
    }
}
