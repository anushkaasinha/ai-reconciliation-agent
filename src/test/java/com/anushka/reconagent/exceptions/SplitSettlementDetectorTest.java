package com.anushka.reconagent.exceptions;

import com.anushka.reconagent.config.ReconciliationProperties;
import com.anushka.reconagent.domain.ExceptionType;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.domain.TransactionType;
import com.anushka.reconagent.exceptions.classifiers.SplitSettlementDetector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SplitSettlementDetectorTest {

    private SplitSettlementDetector detector;
    private ReconciliationProperties props;

    @BeforeEach
    void setUp() {
        detector = new SplitSettlementDetector();
        props = new ReconciliationProperties();
        props.setDateWindowDays(3);
        props.setRoundingTolerance(new BigDecimal("1.00"));
        props.setSplitSettlementMaxCandidates(4);
    }

    @Test
    void testDetects2WaySplitSettlement() {
        SettlementRecord settlement = new SettlementRecord("SET_4521", "UTR_100", TransactionType.PAYMENT,
                new BigDecimal("9998.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("9998.00"), LocalDate.of(2026, 8, 10));

        LedgerRecord l1 = new LedgerRecord("ORD_1042", "pay_a", "Alice", new BigDecimal("5000.00"), LocalDate.of(2026, 8, 9));
        LedgerRecord l2 = new LedgerRecord("ORD_1043", "pay_b", "Bob", new BigDecimal("4999.00"), LocalDate.of(2026, 8, 9));
        LedgerRecord l3 = new LedgerRecord("ORD_9999", "pay_c", "Charlie", new BigDecimal("1234.00"), LocalDate.of(2026, 8, 9));

        ClassifierResult result = detector.detect(settlement, Collections.singletonList(settlement), Arrays.asList(l1, l2, l3), props);

        assertNotNull(result);
        assertEquals(ExceptionType.SPLIT_SETTLEMENT, result.getType());
        assertEquals(2, result.getCandidates().size());
        assertTrue(result.getCandidates().stream().anyMatch(c -> c.getOrderId().equalsIgnoreCase("ORD_1042")));
        assertTrue(result.getCandidates().stream().anyMatch(c -> c.getOrderId().equalsIgnoreCase("ORD_1043")));
    }

    @Test
    void testNoSplitWhenAmountsDoNotSum() {
        SettlementRecord settlement = new SettlementRecord("SET_4522", "UTR_101", TransactionType.PAYMENT,
                new BigDecimal("9998.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("9998.00"), LocalDate.of(2026, 8, 10));

        LedgerRecord l1 = new LedgerRecord("ORD_1042", "pay_a", "Alice", new BigDecimal("1000.00"), LocalDate.of(2026, 8, 9));
        LedgerRecord l2 = new LedgerRecord("ORD_1043", "pay_b", "Bob", new BigDecimal("2000.00"), LocalDate.of(2026, 8, 9));

        ClassifierResult result = detector.detect(settlement, Collections.singletonList(settlement), Arrays.asList(l1, l2), props);

        assertNull(result);
    }
}
