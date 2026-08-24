package com.anushka.reconagent.ingestion;

import com.anushka.reconagent.domain.GroundTruthRecord;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.repository.GroundTruthRecordRepository;
import com.anushka.reconagent.repository.LedgerRecordRepository;
import com.anushka.reconagent.repository.SettlementRecordRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ingest")
@Tag(name = "Ingestion", description = "Endpoints for uploading CSV data (settlements, ledger, ground truth)")
public class CsvUploadController {

    private final CsvParserService csvParserService;
    private final SettlementRecordRepository settlementRepository;
    private final LedgerRecordRepository ledgerRepository;
    private final GroundTruthRecordRepository groundTruthRepository;

    public CsvUploadController(CsvParserService csvParserService,
                               SettlementRecordRepository settlementRepository,
                               LedgerRecordRepository ledgerRepository,
                               GroundTruthRecordRepository groundTruthRepository) {
        this.csvParserService = csvParserService;
        this.settlementRepository = settlementRepository;
        this.ledgerRepository = ledgerRepository;
        this.groundTruthRepository = groundTruthRepository;
    }

    @PostMapping(value = "/settlements", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.TEXT_PLAIN_VALUE, "text/csv"})
    @Operation(summary = "Upload Settlement CSV file or raw string")
    public ResponseEntity<Map<String, Object>> uploadSettlements(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestBody(required = false) String rawCsv) throws Exception {

        InputStream inputStream = getInputStream(file, rawCsv);
        List<SettlementRecord> records = csvParserService.parseSettlementsCsv(inputStream);
        settlementRepository.saveAll(records);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("count", records.size());
        response.put("message", "Settlements ingested successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/ledger", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.TEXT_PLAIN_VALUE, "text/csv"})
    @Operation(summary = "Upload Ledger CSV file or raw string")
    public ResponseEntity<Map<String, Object>> uploadLedger(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestBody(required = false) String rawCsv) throws Exception {

        InputStream inputStream = getInputStream(file, rawCsv);
        List<LedgerRecord> records = csvParserService.parseLedgerCsv(inputStream);
        ledgerRepository.saveAll(records);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("count", records.size());
        response.put("message", "Ledger records ingested successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/ground-truth", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.TEXT_PLAIN_VALUE, "text/csv"})
    @Operation(summary = "Upload Ground Truth CSV file or raw string (for accuracy evaluation)")
    public ResponseEntity<Map<String, Object>> uploadGroundTruth(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestBody(required = false) String rawCsv) throws Exception {

        InputStream inputStream = getInputStream(file, rawCsv);
        List<GroundTruthRecord> records = csvParserService.parseGroundTruthCsv(inputStream);
        groundTruthRepository.saveAll(records);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("count", records.size());
        response.put("message", "Ground truth records ingested successfully");
        return ResponseEntity.ok(response);
    }

    private InputStream getInputStream(MultipartFile file, String rawCsv) throws Exception {
        if (file != null && !file.isEmpty()) {
            return file.getInputStream();
        } else if (rawCsv != null && !rawCsv.trim().isEmpty()) {
            return new ByteArrayInputStream(rawCsv.getBytes(StandardCharsets.UTF_8));
        } else {
            throw new IllegalArgumentException("Either 'file' upload parameter or CSV request body must be provided");
        }
    }
}
