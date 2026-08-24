package com.anushka.reconagent.ingestion;

import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.domain.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvParserServiceTest {

    private CsvParserService csvParserService;

    @BeforeEach
    void setUp() {
        NormalizationService normalizationService = new NormalizationService();
        csvParserService = new CsvParserService(normalizationService);
    }

    @Test
    void testParseSettlementsCsv() {
        String csv = "settlement_id,utr,transaction_type,gross_amount,razorpay_fee,tax,settled_amount,settlement_date\n" +
                "SET_4521,UTR9876,PAYMENT,10000.00,1.69,0.31,9998.00,2026-08-10\n";
        InputStream stream = new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8));
        List<SettlementRecord> records = csvParserService.parseSettlementsCsv(stream);

        assertEquals(1, records.size());
        SettlementRecord s = records.get(0);
        assertEquals("SET_4521", s.getSettlementId());
        assertEquals("UTR9876", s.getUtr());
        assertEquals(TransactionType.PAYMENT, s.getTransactionType());
        assertEquals(new BigDecimal("9998.0000"), s.getSettledAmount());
        assertEquals(LocalDate.of(2026, 8, 10), s.getSettlementDate());
    }

    @Test
    void testParseLedgerCsv() {
        String csv = "order_id,payment_id,customer_name,amount,order_date\n" +
                "ORD_1042,pay_abc123,Rahul Kumar,9998.00,2026-08-09\n";
        InputStream stream = new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8));
        List<LedgerRecord> records = csvParserService.parseLedgerCsv(stream);

        assertEquals(1, records.size());
        LedgerRecord l = records.get(0);
        assertEquals("ORD_1042", l.getOrderId());
        assertEquals("pay_abc123", l.getPaymentId());
        assertEquals("Rahul Kumar", l.getCustomerName());
        assertEquals(new BigDecimal("9998.0000"), l.getAmount());
        assertEquals(LocalDate.of(2026, 8, 9), l.getOrderDate());
    }
}
