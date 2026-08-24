package com.anushka.reconagent.orchestration;

import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.evaluation.ThroughputBenchmarkService;
import com.anushka.reconagent.evaluation.dto.ThroughputBenchmarkDto;
import com.anushka.reconagent.repository.*;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PipelineStressTest {

    private static final Logger log = LoggerFactory.getLogger(PipelineStressTest.class);

    @Autowired
    private SettlementRecordRepository settlementRepository;

    @Autowired
    private LedgerRecordRepository ledgerRepository;

    @Autowired
    private GroundTruthRecordRepository groundTruthRepository;

    @Autowired
    private ReconciliationOrchestrator orchestrator;

    @Autowired
    private ThroughputBenchmarkService benchmarkService;

    @Test
    void test1000RecordsBatchStressTest() {
        settlementRepository.deleteAll();
        ledgerRepository.deleteAll();
        groundTruthRepository.deleteAll();

        List<SettlementRecord> settlements = new ArrayList<>();
        List<LedgerRecord> ledgerRecords = new ArrayList<>();
        List<GroundTruthRecord> groundTruths = new ArrayList<>();

        LocalDate date = LocalDate.of(2026, 8, 10);

        // Generate 1,000 records
        for (int i = 1; i <= 1000; i++) {
            String sid = String.format("SET_STRESS_%04d", i);
            String pid = String.format("pay_stress_%04d", i);
            String oid = String.format("ORD_STRESS_%04d", i);

            BigDecimal amount = BigDecimal.valueOf(500 + i).setScale(4, RoundingMode.HALF_UP);
            BigDecimal fee = amount.multiply(new BigDecimal("0.02")).setScale(4, RoundingMode.HALF_UP);
            BigDecimal tax = fee.multiply(new BigDecimal("0.18")).setScale(4, RoundingMode.HALF_UP);
            BigDecimal settled = amount.subtract(fee).subtract(tax);

            settlements.add(new SettlementRecord(sid, "UTR_STRESS_" + i, TransactionType.PAYMENT, amount, fee, tax, settled, date));
            ledgerRecords.add(new LedgerRecord(oid, sid, "Customer " + i, settled, date.minusDays(1)));
            groundTruths.add(new GroundTruthRecord(sid, null, Collections.singletonList(oid), MatchStatus.MATCHED));
        }

        settlementRepository.saveAll(settlements);
        ledgerRepository.saveAll(ledgerRecords);
        groundTruthRepository.saveAll(groundTruths);

        long start = System.currentTimeMillis();
        ReconciliationSummaryDto summary = orchestrator.runReconciliationPipeline();
        long duration = System.currentTimeMillis() - start;

        ThroughputBenchmarkDto benchmark = benchmarkService.getBenchmark();

        log.info("=== STRESS TEST RESULTS ===");
        log.info("Total Records Processed: {}", benchmark.getRecordsProcessed());
        log.info("Total Duration: {} sec", benchmark.getTotalTimeSeconds());
        log.info("Throughput: {} records/sec", benchmark.getThroughputPerSecond());
        log.info("LLM Call Count: {}", benchmark.getLlmCallCount());

        assertEquals(1000, summary.getTotalRecords());
        assertEquals(1000, summary.getMatched());
        assertTrue(duration < 5000, "1,000 record reconciliation pipeline should complete under 5 seconds");
    }
}
