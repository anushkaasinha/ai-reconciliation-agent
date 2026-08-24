package com.anushka.reconagent.evaluation;

import com.anushka.reconagent.evaluation.dto.AccuracyEvaluationDto;
import com.anushka.reconagent.evaluation.dto.ThroughputBenchmarkDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/evaluation")
@Tag(name = "Evaluation", description = "Endpoints for ground-truth accuracy evaluation and throughput benchmarking")
public class EvaluationController {

    private final AccuracyEvaluationService accuracyService;
    private final ThroughputBenchmarkService benchmarkService;

    public EvaluationController(AccuracyEvaluationService accuracyService,
                                ThroughputBenchmarkService benchmarkService) {
        this.accuracyService = accuracyService;
        this.benchmarkService = benchmarkService;
    }

    @GetMapping("/accuracy")
    @Operation(summary = "Get accuracy, precision, and recall metrics against ground-truth dataset")
    public ResponseEntity<AccuracyEvaluationDto> getAccuracy() {
        return ResponseEntity.ok(accuracyService.evaluateAccuracy());
    }

    @GetMapping("/throughput")
    @Operation(summary = "Get processing throughput metrics, total time, and LLM call counts/latency")
    public ResponseEntity<ThroughputBenchmarkDto> getThroughput() {
        return ResponseEntity.ok(benchmarkService.getBenchmark());
    }
}
