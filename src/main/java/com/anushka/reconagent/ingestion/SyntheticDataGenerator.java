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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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
        // Clear existing data
        settlementRepository.deleteAll();
        ledgerRepository.deleteAll();
        groundTruthRepository.deleteAll();

        List<SettlementRecord> settlements = new ArrayList<>();
        List<LedgerRecord> ledgerRecords = new ArrayList<>();
        List<GroundTruthRecord> groundTruths = new ArrayList<>();

        LocalDate baseDate = LocalDate.of(2026, 8, 10);

        // 1. Clean 1:1 Exact Reference matches (~35 records)
        for (int i = 1; i <= 35; i++) {
            String sid = String.format("SET_%04d", i);
            String pid = String.format("pay_ref_%04d", i);
            String oid = String.format("ORD_%04d", i);
            BigDecimal amount = BigDecimal.valueOf(1000 + (i * 50)).setScale(4, RoundingMode.HALF_UP);
            BigDecimal fee = amount.multiply(new BigDecimal("0.02")).setScale(4, RoundingMode.HALF_UP);
            BigDecimal tax = fee.multiply(new BigDecimal("0.18")).setScale(4, RoundingMode.HALF_UP);
            BigDecimal settled = amount.subtract(fee).subtract(tax);

            settlements.add(new SettlementRecord(sid, "UTR" + (1000 + i), TransactionType.PAYMENT, amount, fee, tax, settled, baseDate));
            ledgerRecords.add(new LedgerRecord(oid, sid, "Customer " + i, settled, baseDate.minusDays(1)));
            groundTruths.add(new GroundTruthRecord(sid, null, Collections.singletonList(oid), MatchStatus.MATCHED));
        }

        // 2. Exact Amount + Date Window matches (~10 records)
        for (int i = 36; i <= 45; i++) {
            String sid = String.format("SET_%04d", i);
            String pid = String.format("pay_no_ref_%04d", i);
            String oid = String.format("ORD_%04d", i);
            BigDecimal amount = BigDecimal.valueOf(500 + (i * 25)).setScale(4, RoundingMode.HALF_UP);

            settlements.add(new SettlementRecord(sid, "UTR" + (1000 + i), TransactionType.PAYMENT, amount, BigDecimal.ZERO, BigDecimal.ZERO, amount, baseDate));
            ledgerRecords.add(new LedgerRecord(oid, pid, "Customer " + i, amount, baseDate.minusDays(2)));
            groundTruths.add(new GroundTruthRecord(sid, null, Collections.singletonList(oid), MatchStatus.MATCHED));
        }

        // 3. 2-Way Split Settlements (3 cases)
        // Case 1: SET_0046 (₹9,998) -> ORD_0046 (₹5,000) + ORD_0047 (₹4,998)
        settlements.add(new SettlementRecord("SET_0046", "UTR2001", TransactionType.PAYMENT, new BigDecimal("10000.00"), new BigDecimal("1.69"), new BigDecimal("0.31"), new BigDecimal("9998.00"), baseDate));
        ledgerRecords.add(new LedgerRecord("ORD_0046", "pay_split_1", "Split User 1", new BigDecimal("5000.00"), baseDate.minusDays(1)));
        ledgerRecords.add(new LedgerRecord("ORD_0047", "pay_split_2", "Split User 2", new BigDecimal("4998.00"), baseDate.minusDays(1)));
        groundTruths.add(new GroundTruthRecord("SET_0046", ExceptionType.SPLIT_SETTLEMENT, Arrays.asList("ORD_0046", "ORD_0047"), MatchStatus.AI_RESOLVED));

        // Case 2: SET_0047 (₹14,990) -> ORD_0048 (₹10,000) + ORD_0049 (₹4,990)
        settlements.add(new SettlementRecord("SET_0047", "UTR2002", TransactionType.PAYMENT, new BigDecimal("15000.00"), new BigDecimal("8.47"), new BigDecimal("1.53"), new BigDecimal("14990.00"), baseDate));
        ledgerRecords.add(new LedgerRecord("ORD_0048", "pay_split_3", "Split User 3", new BigDecimal("10000.00"), baseDate.minusDays(1)));
        ledgerRecords.add(new LedgerRecord("ORD_0049", "pay_split_4", "Split User 4", new BigDecimal("4990.00"), baseDate.minusDays(1)));
        groundTruths.add(new GroundTruthRecord("SET_0047", ExceptionType.SPLIT_SETTLEMENT, Arrays.asList("ORD_0048", "ORD_0049"), MatchStatus.AI_RESOLVED));

        // 4. 3-Way Split Settlement (1 case)
        // SET_0048 (₹7,500) -> ORD_0050 (₹2,500) + ORD_0051 (₹2,500) + ORD_0052 (₹2,500)
        settlements.add(new SettlementRecord("SET_0048", "UTR2003", TransactionType.PAYMENT, new BigDecimal("7500.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("7500.00"), baseDate));
        ledgerRecords.add(new LedgerRecord("ORD_0050", "pay_split_5", "Split User 5", new BigDecimal("2500.00"), baseDate.minusDays(1)));
        ledgerRecords.add(new LedgerRecord("ORD_0051", "pay_split_6", "Split User 6", new BigDecimal("2500.00"), baseDate.minusDays(1)));
        ledgerRecords.add(new LedgerRecord("ORD_0052", "pay_split_7", "Split User 7", new BigDecimal("2500.00"), baseDate.minusDays(1)));
        groundTruths.add(new GroundTruthRecord("SET_0048", ExceptionType.SPLIT_SETTLEMENT, Arrays.asList("ORD_0050", "ORD_0051", "ORD_0052"), MatchStatus.AI_RESOLVED));

        // 5. Fee/Tax Mismatch Cases (2 cases)
        // SET_0049 (₹4,900 settled vs ₹5,000 gross) -> ORD_0053 (₹5,000)
        settlements.add(new SettlementRecord("SET_0049", "UTR2004", TransactionType.PAYMENT, new BigDecimal("5000.00"), new BigDecimal("84.75"), new BigDecimal("15.25"), new BigDecimal("4900.00"), baseDate));
        ledgerRecords.add(new LedgerRecord("ORD_0053", "pay_fee_1", "Fee Tax User", new BigDecimal("5000.00"), baseDate.minusDays(1)));
        groundTruths.add(new GroundTruthRecord("SET_0049", ExceptionType.FEE_TAX_MISMATCH, Collections.singletonList("ORD_0053"), MatchStatus.AI_RESOLVED));

        // 6. Rounding Difference Cases (2 cases)
        // SET_0050 (₹2,999.50) -> ORD_0054 (₹3,000.00)
        settlements.add(new SettlementRecord("SET_0050", "UTR2005", TransactionType.PAYMENT, new BigDecimal("3000.00"), new BigDecimal("0.50"), BigDecimal.ZERO, new BigDecimal("2999.50"), baseDate));
        ledgerRecords.add(new LedgerRecord("ORD_0054", "pay_round_1", "Rounding User", new BigDecimal("3000.00"), baseDate.minusDays(1)));
        groundTruths.add(new GroundTruthRecord("SET_0050", ExceptionType.ROUNDING_DIFF, Collections.singletonList("ORD_0054"), MatchStatus.AI_RESOLVED));

        // 7. Partial Refund Case (1 case)
        // Ledger payment of ₹5,000 with linked ₹1,000 refund -> Expected settlement contribution ₹4,000
        settlements.add(new SettlementRecord("SET_0051", "UTR2006", TransactionType.PAYMENT, new BigDecimal("4000.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("4000.00"), baseDate));
        ledgerRecords.add(new LedgerRecord("ORD_0055", "pay_partial_1", "Partial Refund User", new BigDecimal("4000.00"), baseDate.minusDays(1)));
        groundTruths.add(new GroundTruthRecord("SET_0051", ExceptionType.PARTIAL_REFUND, Collections.singletonList("ORD_0055"), MatchStatus.AI_RESOLVED));

        // 8. Duplicate Settlements (2 cases)
        settlements.add(new SettlementRecord("SET_0052", "UTR_DUP_99", TransactionType.PAYMENT, new BigDecimal("1200.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("1200.00"), baseDate));
        settlements.add(new SettlementRecord("SET_0053", "UTR_DUP_99", TransactionType.PAYMENT, new BigDecimal("1200.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("1200.00"), baseDate));
        ledgerRecords.add(new LedgerRecord("ORD_0056", "pay_dup_1", "Dup User", new BigDecimal("1200.00"), baseDate.minusDays(1)));
        groundTruths.add(new GroundTruthRecord("SET_0052", ExceptionType.DUPLICATE, Collections.singletonList("ORD_0056"), MatchStatus.AI_RESOLVED));
        groundTruths.add(new GroundTruthRecord("SET_0053", ExceptionType.DUPLICATE, Collections.singletonList("ORD_0056"), MatchStatus.AI_RESOLVED));

        // 9. Orphan Settlements (2 cases)
        settlements.add(new SettlementRecord("SET_0054", "UTR_ORPHAN_1", TransactionType.ADJUSTMENT, new BigDecimal("8888.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("8888.00"), baseDate));
        settlements.add(new SettlementRecord("SET_0055", "UTR_ORPHAN_2", TransactionType.PAYMENT, new BigDecimal("7777.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("7777.00"), baseDate));
        groundTruths.add(new GroundTruthRecord("SET_0054", ExceptionType.ORPHAN_SETTLEMENT, Collections.emptyList(), MatchStatus.UNRESOLVED));
        groundTruths.add(new GroundTruthRecord("SET_0055", ExceptionType.ORPHAN_SETTLEMENT, Collections.emptyList(), MatchStatus.UNRESOLVED));

        // 10. Orphan Ledger Records (2 cases)
        ledgerRecords.add(new LedgerRecord("ORD_0057", "pay_orphan_l1", "Orphan Ledger 1", new BigDecimal("6666.00"), baseDate.minusDays(1)));
        ledgerRecords.add(new LedgerRecord("ORD_0058", "pay_orphan_l2", "Orphan Ledger 2", new BigDecimal("5555.00"), baseDate.minusDays(1)));

        settlementRepository.saveAll(settlements);
        ledgerRepository.saveAll(ledgerRecords);
        groundTruthRepository.saveAll(groundTruths);
    }
}
