package com.anushka.reconagent.ingestion;

import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.repository.GroundTruthRecordRepository;
import com.anushka.reconagent.repository.LedgerRecordRepository;
import com.anushka.reconagent.repository.SettlementRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class SyntheticDataGenerator {

    private final SettlementRecordRepository settlementRepository;
    private final LedgerRecordRepository ledgerRepository;
    private final GroundTruthRecordRepository groundTruthRepository;

    public SyntheticDataGenerator(SettlementRecordRepository settlementRepository,
                                  LedgerRecordRepository ledgerRepository,
                                  GroundTruthRecordRepository groundTruthRepository) {
        this.settlementRepository = settlementRepository;
        this.ledgerRepository = ledgerRepository;
        this.groundTruthRepository = groundTruthRepository;
    }

    @Transactional
    public void generateAndSeedSyntheticData() {
        seedScenario(DemoScenario.COMPREHENSIVE_DEMO);
    }

    @Transactional
    public Map<String, Integer> seedScenario(DemoScenario scenario) {
        settlementRepository.deleteAll();
        ledgerRepository.deleteAll();
        groundTruthRepository.deleteAll();

        List<SettlementRecord> settlements = new ArrayList<>();
        List<LedgerRecord> ledgerRecords = new ArrayList<>();
        List<GroundTruthRecord> groundTruths = new ArrayList<>();

        Map<String, Integer> breakdown = new LinkedHashMap<>();

        LocalDate baseDate = LocalDate.of(2026, 8, 10);

        if (scenario == DemoScenario.COMPREHENSIVE_DEMO || scenario == DemoScenario.EXACT_MATCH) {
            int count = (scenario == DemoScenario.EXACT_MATCH) ? 20 : 65;
            for (int i = 1; i <= count; i++) {
                String sid = String.format("SET_EXACT_%03d", i);
                String pid = String.format("pay_exact_%03d", i);
                String oid = String.format("ORD_EXACT_%03d", i);
                BigDecimal amount = BigDecimal.valueOf(1000 + (i * 20)).setScale(4, RoundingMode.HALF_UP);
                BigDecimal fee = amount.multiply(new BigDecimal("0.02")).setScale(4, RoundingMode.HALF_UP);
                BigDecimal tax = fee.multiply(new BigDecimal("0.18")).setScale(4, RoundingMode.HALF_UP);
                BigDecimal settled = amount.subtract(fee).subtract(tax);

                settlements.add(new SettlementRecord(sid, "UTR_EX_" + i, TransactionType.PAYMENT, amount, fee, tax, settled, baseDate));
                ledgerRecords.add(new LedgerRecord(oid, sid, "Customer Exact " + i, settled, baseDate.minusDays(1)));
                groundTruths.add(new GroundTruthRecord(sid, null, Collections.singletonList(oid), MatchStatus.MATCHED));
            }
            breakdown.put("EXACT_MATCH", count);
        }

        if (scenario == DemoScenario.COMPREHENSIVE_DEMO || scenario == DemoScenario.FEE_TAX_MISMATCH) {
            int count = (scenario == DemoScenario.FEE_TAX_MISMATCH) ? 10 : 10;
            for (int i = 1; i <= count; i++) {
                String sid = String.format("SET_FEE_%03d", i);
                String pid = String.format("pay_fee_%03d", i);
                String oid = String.format("ORD_FEE_%03d", i);
                BigDecimal gross = BigDecimal.valueOf(3000 + (i * 100)).setScale(4, RoundingMode.HALF_UP);
                BigDecimal fee = new BigDecimal("50.0000");
                BigDecimal tax = new BigDecimal("9.0000");
                BigDecimal settled = gross.subtract(fee).subtract(tax);

                settlements.add(new SettlementRecord(sid, "UTR_FEE_" + i, TransactionType.PAYMENT, gross, fee, tax, settled, baseDate));
                // Ledger recorded the gross amount before Razorpay fee/tax deduction (diff 59.00 > tolerance 1.00, so bypasses Phase 1)
                ledgerRecords.add(new LedgerRecord(oid, pid, "Customer Fee " + i, gross, baseDate.minusDays(1)));
                groundTruths.add(new GroundTruthRecord(sid, ExceptionType.FEE_TAX_MISMATCH, Collections.singletonList(oid), MatchStatus.AI_RESOLVED));
            }
            breakdown.put("FEE_TAX_MISMATCH", count);
        }

        if (scenario == DemoScenario.COMPREHENSIVE_DEMO || scenario == DemoScenario.SPLIT_SETTLEMENT) {
            int count = (scenario == DemoScenario.SPLIT_SETTLEMENT) ? 8 : 8;
            for (int i = 1; i <= count; i++) {
                String sid = String.format("SET_SPLIT_%03d", i);
                String oid1 = String.format("ORD_SPLIT_%03d_A", i);
                String oid2 = String.format("ORD_SPLIT_%03d_B", i);

                BigDecimal amt1 = BigDecimal.valueOf(4000 + (i * 50)).setScale(4, RoundingMode.HALF_UP);
                BigDecimal amt2 = BigDecimal.valueOf(3000 + (i * 30)).setScale(4, RoundingMode.HALF_UP);
                BigDecimal totalSettled = amt1.add(amt2);

                settlements.add(new SettlementRecord(sid, "UTR_SPLIT_" + i, TransactionType.PAYMENT, totalSettled, BigDecimal.ZERO, BigDecimal.ZERO, totalSettled, baseDate));
                ledgerRecords.add(new LedgerRecord(oid1, "pay_sp1_" + i, "Split Cust 1", amt1, baseDate.minusDays(1)));
                ledgerRecords.add(new LedgerRecord(oid2, "pay_sp2_" + i, "Split Cust 2", amt2, baseDate.minusDays(1)));
                groundTruths.add(new GroundTruthRecord(sid, ExceptionType.SPLIT_SETTLEMENT, Arrays.asList(oid1, oid2), MatchStatus.AI_RESOLVED));
            }
            breakdown.put("SPLIT_SETTLEMENT", count);
        }

        if (scenario == DemoScenario.COMPREHENSIVE_DEMO || scenario == DemoScenario.DUPLICATE) {
            int count = (scenario == DemoScenario.DUPLICATE) ? 5 : 5;
            for (int i = 1; i <= count; i++) {
                String sid1 = String.format("SET_DUP_%03d_A", i);
                String sid2 = String.format("SET_DUP_%03d_B", i);
                String oid1 = String.format("ORD_DUP_%03d_A", i);
                String oid2 = String.format("ORD_DUP_%03d_B", i);
                String sharedUtr = "UTR_DUP_SHARED_" + i;
                BigDecimal amount = BigDecimal.valueOf(2500 + (i * 40)).setScale(4, RoundingMode.HALF_UP);

                settlements.add(new SettlementRecord(sid1, sharedUtr, TransactionType.PAYMENT, amount, BigDecimal.ZERO, BigDecimal.ZERO, amount, baseDate));
                settlements.add(new SettlementRecord(sid2, sharedUtr, TransactionType.PAYMENT, amount, BigDecimal.ZERO, BigDecimal.ZERO, amount, baseDate));
                ledgerRecords.add(new LedgerRecord(oid1, "pay_dup1_" + i, "Dup Cust A " + i, amount, baseDate.minusDays(1)));
                ledgerRecords.add(new LedgerRecord(oid2, "pay_dup2_" + i, "Dup Cust B " + i, amount, baseDate.minusDays(1)));

                groundTruths.add(new GroundTruthRecord(sid1, ExceptionType.DUPLICATE, Collections.singletonList(oid1), MatchStatus.AI_RESOLVED));
                groundTruths.add(new GroundTruthRecord(sid2, ExceptionType.DUPLICATE, Collections.singletonList(oid2), MatchStatus.AI_RESOLVED));
            }
            breakdown.put("DUPLICATE", count * 2);
        }

        if (scenario == DemoScenario.COMPREHENSIVE_DEMO || scenario == DemoScenario.ROUNDING) {
            int count = (scenario == DemoScenario.ROUNDING) ? 5 : 5;
            for (int i = 1; i <= count; i++) {
                String sid = String.format("SET_ROUND_%03d", i);
                String oid = String.format("ORD_ROUND_%03d", i);
                BigDecimal baseAmt = BigDecimal.valueOf(1500 + (i * 20)).setScale(4, RoundingMode.HALF_UP);
                BigDecimal settledAmt = baseAmt.subtract(new BigDecimal("0.5000"));

                settlements.add(new SettlementRecord(sid, "UTR_ROUND_" + i, TransactionType.PAYMENT, baseAmt, new BigDecimal("0.5000"), BigDecimal.ZERO, settledAmt, baseDate));
                ledgerRecords.add(new LedgerRecord(oid, "pay_rnd_" + i, "Rounding Cust " + i, baseAmt, baseDate.minusDays(1)));
                groundTruths.add(new GroundTruthRecord(sid, ExceptionType.ROUNDING_DIFF, Collections.singletonList(oid), MatchStatus.MATCHED));
            }
            breakdown.put("ROUNDING", count);
        }

        if (scenario == DemoScenario.COMPREHENSIVE_DEMO || scenario == DemoScenario.ORPHAN) {
            int count = (scenario == DemoScenario.ORPHAN) ? 4 : 4;
            for (int i = 1; i <= count; i++) {
                String sid = String.format("SET_ORPHAN_%03d", i);
                BigDecimal amount = BigDecimal.valueOf(9990 + (i * 10)).setScale(4, RoundingMode.HALF_UP);

                settlements.add(new SettlementRecord(sid, "UTR_ORPHAN_" + i, TransactionType.ADJUSTMENT, amount, BigDecimal.ZERO, BigDecimal.ZERO, amount, baseDate));
                groundTruths.add(new GroundTruthRecord(sid, ExceptionType.ORPHAN_SETTLEMENT, Collections.emptyList(), MatchStatus.UNRESOLVED));
            }
            breakdown.put("ORPHAN", count);
        }

        if (scenario == DemoScenario.COMPREHENSIVE_DEMO || scenario == DemoScenario.AMBIGUOUS_AI) {
            int count = (scenario == DemoScenario.AMBIGUOUS_AI) ? 3 : 3;
            for (int i = 1; i <= count; i++) {
                String sid = String.format("SET_AMBIG_%03d", i);
                String targetOid = String.format("ORD_AMBIG_%03d_TARGET", i);
                String distractorOid = String.format("ORD_AMBIG_%03d_DISTRACTOR", i);

                BigDecimal targetAmt = BigDecimal.valueOf(8000 + (i * 100)).setScale(4, RoundingMode.HALF_UP);
                BigDecimal distractorAmt = targetAmt.subtract(new BigDecimal("0.3000"));

                settlements.add(new SettlementRecord(sid, "UTR_AMBIG_" + i, TransactionType.PAYMENT, targetAmt, BigDecimal.ZERO, BigDecimal.ZERO, targetAmt, baseDate));
                ledgerRecords.add(new LedgerRecord(targetOid, "pay_amb1_" + i, "Ambig Target " + i, targetAmt, baseDate.minusDays(1)));
                ledgerRecords.add(new LedgerRecord(distractorOid, "pay_amb2_" + i, "Ambig Distractor " + i, distractorAmt, baseDate.minusDays(1)));

                groundTruths.add(new GroundTruthRecord(sid, ExceptionType.FEE_TAX_MISMATCH, Collections.singletonList(targetOid), MatchStatus.AI_RESOLVED));
            }
            breakdown.put("AMBIGUOUS_AI", count);
        }

        settlementRepository.saveAll(settlements);
        ledgerRepository.saveAll(ledgerRecords);
        groundTruthRepository.saveAll(groundTruths);

        return breakdown;
    }
}
