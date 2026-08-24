package com.anushka.reconagent.ingestion;

import com.anushka.reconagent.domain.GroundTruthRecord;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.domain.TransactionType;
import com.anushka.reconagent.domain.ExceptionType;
import com.anushka.reconagent.domain.MatchStatus;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CsvParserService {

    private final NormalizationService normalizationService;

    public CsvParserService(NormalizationService normalizationService) {
        this.normalizationService = normalizationService;
    }

    public List<SettlementRecord> parseSettlementsCsv(InputStream inputStream) {
        List<SettlementRecord> records = new ArrayList<>();
        try (Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
             CSVParser csvParser = CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .build()
                     .parse(reader)) {

            for (CSVRecord record : csvParser) {
                String settlementId = normalizationService.normalizeId(getRecordValue(record, "settlement_id", "settlementId"));
                String utr = normalizationService.normalizeId(getRecordValue(record, "utr"));
                String txTypeStr = getRecordValue(record, "transaction_type", "transactionType");
                TransactionType txType = TransactionType.PAYMENT;
                if (txTypeStr != null && !txTypeStr.trim().isEmpty()) {
                    try {
                        txType = TransactionType.valueOf(txTypeStr.trim().toUpperCase());
                    } catch (IllegalArgumentException e) {
                        txType = TransactionType.PAYMENT;
                    }
                }

                BigDecimal grossAmount = normalizationService.parseAmount(getRecordValue(record, "gross_amount", "grossAmount"));
                BigDecimal fee = normalizationService.parseAmount(getRecordValue(record, "razorpay_fee", "razorpayFee", "fee"));
                BigDecimal tax = normalizationService.parseAmount(getRecordValue(record, "tax"));
                BigDecimal settledAmount = normalizationService.parseAmount(getRecordValue(record, "settled_amount", "settledAmount"));

                // If settledAmount was missing in CSV, calculate gross - fee - tax
                if (settledAmount.compareTo(BigDecimal.ZERO) == 0 && grossAmount.compareTo(BigDecimal.ZERO) > 0) {
                    settledAmount = grossAmount.subtract(fee).subtract(tax);
                }

                String dateStr = getRecordValue(record, "settlement_date", "settlementDate", "date");

                SettlementRecord settlement = new SettlementRecord(
                        settlementId, utr, txType, grossAmount, fee, tax, settledAmount,
                        normalizationService.parseDate(dateStr)
                );
                records.add(settlement);
            }
        } catch (java.lang.Exception e) {
            throw new RuntimeException("Failed to parse settlement CSV: " + e.getMessage(), e);
        }
        return records;
    }

    public List<LedgerRecord> parseLedgerCsv(InputStream inputStream) {
        List<LedgerRecord> records = new ArrayList<>();
        try (Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
             CSVParser csvParser = CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .build()
                     .parse(reader)) {

            for (CSVRecord record : csvParser) {
                String orderId = normalizationService.normalizeId(getRecordValue(record, "order_id", "orderId"));
                String paymentId = normalizationService.normalizeId(getRecordValue(record, "payment_id", "paymentId"));
                String customerName = getRecordValue(record, "customer_name", "customerName", "customer");
                BigDecimal amount = normalizationService.parseAmount(getRecordValue(record, "amount"));
                String dateStr = getRecordValue(record, "order_date", "orderDate", "date");

                LedgerRecord ledger = new LedgerRecord(
                        orderId, paymentId, customerName, amount,
                        normalizationService.parseDate(dateStr)
                );
                records.add(ledger);
            }
        } catch (java.lang.Exception e) {
            throw new RuntimeException("Failed to parse ledger CSV: " + e.getMessage(), e);
        }
        return records;
    }

    public List<GroundTruthRecord> parseGroundTruthCsv(InputStream inputStream) {
        List<GroundTruthRecord> records = new ArrayList<>();
        try (Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
             CSVParser csvParser = CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .build()
                     .parse(reader)) {

            for (CSVRecord record : csvParser) {
                String settlementId = normalizationService.normalizeId(getRecordValue(record, "settlement_id", "settlementId"));
                String typeStr = getRecordValue(record, "ground_truth_type", "groundTruthType", "type");
                ExceptionType type = null;
                if (typeStr != null && !typeStr.trim().isEmpty() && !"null".equalsIgnoreCase(typeStr.trim())) {
                    try {
                        type = ExceptionType.valueOf(typeStr.trim().toUpperCase());
                    } catch (IllegalArgumentException ignored) {}
                }

                String orderIdsStr = getRecordValue(record, "ground_truth_order_ids", "groundTruthOrderIds", "orderIds");
                List<String> orderIds = new ArrayList<>();
                if (orderIdsStr != null && !orderIdsStr.trim().isEmpty()) {
                    orderIds = Arrays.stream(orderIdsStr.split("[;|,\\s]+"))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .collect(Collectors.toList());
                }

                String statusStr = getRecordValue(record, "ground_truth_status", "groundTruthStatus", "status");
                MatchStatus status = MatchStatus.MATCHED;
                if (statusStr != null && !statusStr.trim().isEmpty()) {
                    try {
                        status = MatchStatus.valueOf(statusStr.trim().toUpperCase());
                    } catch (IllegalArgumentException ignored) {}
                }

                records.add(new GroundTruthRecord(settlementId, type, orderIds, status));
            }
        } catch (java.lang.Exception e) {
            throw new RuntimeException("Failed to parse ground truth CSV: " + e.getMessage(), e);
        }
        return records;
    }

    private String getRecordValue(CSVRecord record, String... possibleHeaders) {
        for (String header : possibleHeaders) {
            if (record.isMapped(header) && record.get(header) != null) {
                return record.get(header);
            }
        }
        return null;
    }
}
