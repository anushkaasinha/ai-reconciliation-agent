package com.anushka.reconagent.orchestration;

import com.anushka.reconagent.domain.DemoScenario;
import com.anushka.reconagent.orchestration.dto.ReconciliationRunRequestDto;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reconcile")
@Tag(name = "Reconciliation", description = "Endpoints for executing scenario-driven reconciliation pipeline")
public class ReconciliationController {

    private final ReconciliationOrchestrator orchestrator;

    public ReconciliationController(ReconciliationOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping("/run")
    @Operation(summary = "Execute reconciliation pipeline end-to-end for a specific scenario (e.g. COMPREHENSIVE_DEMO, EXACT_MATCH)")
    public ResponseEntity<ReconciliationSummaryDto> runPipeline(
            @RequestBody(required = false) ReconciliationRunRequestDto requestDto,
            @RequestParam(value = "testScenario", required = false) DemoScenario paramScenario) {

        DemoScenario scenario = paramScenario;
        if (scenario == null && requestDto != null) {
            scenario = requestDto.getTestScenario();
        }
        if (scenario == null) {
            scenario = DemoScenario.COMPREHENSIVE_DEMO;
        }

        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline(scenario, false);
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/seed")
    @Operation(summary = "Generate scenario dataset and execute reconciliation pipeline")
    public ResponseEntity<ReconciliationSummaryDto> seedAndRun(
            @RequestParam(value = "testScenario", required = false, defaultValue = "COMPREHENSIVE_DEMO") DemoScenario scenario) {

        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline(scenario, true);
        return ResponseEntity.ok(summary);
    }
}
