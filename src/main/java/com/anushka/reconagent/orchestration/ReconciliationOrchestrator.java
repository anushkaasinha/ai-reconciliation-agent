package com.anushka.reconagent.orchestration;

import com.anushka.reconagent.candidates.CandidateGeneratorService;
import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.evaluation.ThroughputBenchmarkService;
import com.anushka.reconagent.exceptions.ExceptionClassifierService;
import com.anushka.reconagent.ingestion.SyntheticDataGenerator;
import com.anushka.reconagent.matching.DeterministicMatchOutcome;
import com.anushka.reconagent.matching.DeterministicMatcherService;
import com.anushka.reconagent.reasoning.LlmReasoningService;
import com.anushka.reconagent.repository.*;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ReconciliationOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(ReconciliationOrchestrator.class);

    private final SettlementRecordRepository settlementRepository;
    private final LedgerRecordRepository ledgerRepository;
    private final MatchResultRepository matchResultRepository;
    private final ExceptionRepository exceptionRepository;
    private final SyntheticDataGenerator syntheticDataGenerator;
    private final DeterministicMatcherService deterministicMatcherService;
    private final ExceptionClassifierService exceptionClassifierService;
    private final CandidateGeneratorService candidateGeneratorService;
    private final LlmReasoningService llmReasoningService;
    private final ThroughputBenchmarkService benchmarkService;

    public ReconciliationOrchestrator(SettlementRecordRepository settlementRepository,
                                      LedgerRecordRepository ledgerRepository,
                                      MatchResultRepository matchResultRepository,
                                      ExceptionRepository exceptionRepository,
                                      SyntheticDataGenerator syntheticDataGenerator,
                                      DeterministicMatcherService deterministicMatcherService,
                                      ExceptionClassifierService exceptionClassifierService,
                                      CandidateGeneratorService candidateGeneratorService,
                                      LlmReasoningService llmReasoningService,
                                      ThroughputBenchmarkService benchmarkService) {
        this.settlementRepository = settlementRepository;
        this.ledgerRepository = ledgerRepository;
        this.matchResultRepository = matchResultRepository;
        this.exceptionRepository = exceptionRepository;
        this.syntheticDataGenerator = syntheticDataGenerator;
        this.deterministicMatcherService = deterministicMatcherService;
        this.exceptionClassifierService = exceptionClassifierService;
        this.candidateGeneratorService = candidateGeneratorService;
        this.llmReasoningService = llmReasoningService;
        this.benchmarkService = benchmarkService;
    }

    @Transactional
    public ReconciliationSummaryDto runReconciliationPipeline() {
        return runReconciliationPipeline(DemoScenario.COMPREHENSIVE_DEMO, false);
    }

    @Transactional
    public ReconciliationSummaryDto runReconciliationPipeline(DemoScenario scenario, boolean autoSeed) {
        Map<String, Integer> scenarioBreakdown = new LinkedHashMap<>();
        if (autoSeed || scenario != null) {
            DemoScenario targetScenario = scenario != null ? scenario : DemoScenario.COMPREHENSIVE_DEMO;
            scenarioBreakdown = syntheticDataGenerator.seedScenario(targetScenario);
        }

        long startTime = System.currentTimeMillis();

        // Clear previous results
        matchResultRepository.deleteAll();
        exceptionRepository.deleteAll();

        List<SettlementRecord> allSettlements = settlementRepository.findAll();
        List<LedgerRecord> allLedger = ledgerRepository.findAll();

        Map<String, SettlementRecord> settlementMap = allSettlements.stream()
                .collect(Collectors.toMap(SettlementRecord::getSettlementId, Function.identity(), (a, b) -> a));

        Map<String, LedgerRecord> ledgerMap = allLedger.stream()
                .collect(Collectors.toMap(LedgerRecord::getOrderId, Function.identity(), (a, b) -> a));

        // --- Phase 1: Deterministic Matching ---
        DeterministicMatchOutcome outcome = deterministicMatcherService.process(allSettlements, allLedger);
        matchResultRepository.saveAll(outcome.getMatchedResults());

        List<SettlementRecord> unmatchedSettlements = outcome.getUnmatchedSettlements();
        List<LedgerRecord> unmatchedLedger = outcome.getUnmatchedLedger();

        // --- Phase 2: Exception Classification ---
        List<Exception> rawExceptions = exceptionClassifierService.classifyExceptions(
                unmatchedSettlements, allSettlements, unmatchedLedger
        );

        // --- Phase 3: Candidate Generation ---
        List<Exception> exceptionCandidates = candidateGeneratorService.processCandidateGeneration(
                rawExceptions, allSettlements, unmatchedLedger
        );
        exceptionRepository.saveAll(exceptionCandidates);

        // --- Phase 4: LLM Reasoning ---
        long llmCallCount = 0;
        long totalLlmLatencyMs = 0;

        for (Exception exception : exceptionCandidates) {
            SettlementRecord settlement = settlementMap.get(exception.getSettlementId());
            List<LedgerRecord> candidateLedger = exception.getCandidateOrderIds().stream()
                    .map(ledgerMap::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            long llmStart = System.currentTimeMillis();
            llmCallCount++;

            MatchResult aiMatchResult = llmReasoningService.reasonAndResolve(exception, settlement, candidateLedger);

            long llmEnd = System.currentTimeMillis();
            totalLlmLatencyMs += (llmEnd - llmStart);

            matchResultRepository.save(aiMatchResult);
            exceptionRepository.save(exception);
        }

        long totalTimeMs = System.currentTimeMillis() - startTime;
        benchmarkService.recordRun(allSettlements.size(), totalTimeMs, llmCallCount, totalLlmLatencyMs);

        long matchedCount = matchResultRepository.findByStatus(MatchStatus.MATCHED).size();
        long aiResolvedCount = matchResultRepository.findByStatus(MatchStatus.AI_RESOLVED).size();
        long unresolvedCount = exceptionRepository.findByResolved(false).size();

        double matchRate = allSettlements.size() > 0
                ? ((double) (matchedCount + aiResolvedCount) / allSettlements.size()) * 100.0
                : 0.0;
        matchRate = BigDecimal.valueOf(matchRate).setScale(1, RoundingMode.HALF_UP).doubleValue();

        Map<String, Object> executionMetrics = new LinkedHashMap<>();
        executionMetrics.put("totalTimeMs", totalTimeMs);
        executionMetrics.put("llmCalls", llmCallCount);

        log.info("Reconciliation Pipeline ({}) Completed in {} ms. Total: {}, Matched: {}, AI Resolved: {}, Unresolved: {}, Match Rate: {}%",
                scenario != null ? scenario.name() : "DEFAULT", totalTimeMs, allSettlements.size(), matchedCount, aiResolvedCount, unresolvedCount, matchRate);

        return new ReconciliationSummaryDto(
                scenario != null ? scenario.name() : DemoScenario.COMPREHENSIVE_DEMO.name(),
                allSettlements.size(),
                matchedCount,
                aiResolvedCount,
                unresolvedCount,
                matchRate,
                scenarioBreakdown,
                executionMetrics
        );
    }
}
