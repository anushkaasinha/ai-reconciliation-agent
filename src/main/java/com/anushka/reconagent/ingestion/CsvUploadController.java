package com.anushka.reconagent.ingestion;

import com.anushka.reconagent.domain.GroundTruthRecord;
import com.anushka.reconagent.domain.IngestedBatch;
import com.anushka.reconagent.domain.LedgerRecord;
import com.anushka.reconagent.domain.SettlementRecord;
import com.anushka.reconagent.repository.GroundTruthRecordRepository;
import com.anushka.reconagent.repository.IngestedBatchRepository;
import com.anushka.reconagent.repository.LedgerRecordRepository;
import com.anushka.reconagent.repository.SettlementRecordRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

@RestController
@RequestMapping("/ingest")
@Tag(name = "CSV Ingestion", description = "Endpoints for uploading settlement and ledger CSV files")
public class CsvUploadController {

    private final CsvParserService csvParserService;
    private final SettlementRecordRepository settlementRepository;
    private final LedgerRecordRepository ledgerRepository;
    private final GroundTruthRecordRepository groundTruthRepository;
    private final IngestedBatchRepository batchRepository;

    public CsvUploadController(CsvParserService csvParserService,
                               SettlementRecordRepository settlementRepository,
                               LedgerRecordRepository ledgerRepository,
                               GroundTruthRecordRepository groundTruthRepository,
                               IngestedBatchRepository batchRepository) {
        this.csvParserService = csvParserService;
        this.settlementRepository = settlementRepository;
        this.ledgerRepository = ledgerRepository;
        this.groundTruthRepository = groundTruthRepository;
        this.batchRepository = batchRepository;
    }

    @PostMapping("/settlements")
    @Operation(summary = "Upload settlement CSV file or raw CSV body (Idempotent)")
    public ResponseEntity<?> uploadSettlements(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestBody(required = false) String csvBody) {

        try {
            String content = extractContent(file, csvBody);
            String hash = calculateHash(content);

            Optional<IngestedBatch> existing = batchRepository.findByFileHash(hash);
            if (existing.isPresent()) {
                Map<String, Object> dupResp = new LinkedHashMap<>();
                dupResp.put("status", "DUPLICATE_BATCH");
                dupResp.put("message", "Settlement batch has already been ingested");
                dupResp.put("batchId", existing.get().getBatchId());
                dupResp.put("recordsCount", existing.get().getRecordCount());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(dupResp);
            }

            InputStream is = new java.io.ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
            List<SettlementRecord> records = csvParserService.parseSettlementsCsv(is);

            settlementRepository.saveAll(records);

            String batchId = "BATCH_SET_" + UUID.randomUUID().toString().substring(0, 8);
            batchRepository.save(new IngestedBatch(batchId, hash, records.size()));

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("status", "SUCCESS");
            resp.put("batchId", batchId);
            resp.put("recordsIngested", records.size());
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to parse settlement CSV: " + e.getMessage());
        }
    }

    @PostMapping("/ledger")
    @Operation(summary = "Upload ledger CSV file or raw CSV body")
    public ResponseEntity<?> uploadLedger(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestBody(required = false) String csvBody) {

        try {
            String content = extractContent(file, csvBody);
            InputStream is = new java.io.ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
            List<LedgerRecord> records = csvParserService.parseLedgerCsv(is);
            ledgerRepository.saveAll(records);

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("status", "SUCCESS");
            resp.put("recordsIngested", records.size());
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to parse ledger CSV: " + e.getMessage());
        }
    }

    @PostMapping("/ground-truth")
    @Operation(summary = "Upload ground truth reference CSV file or raw CSV body")
    public ResponseEntity<?> uploadGroundTruth(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestBody(required = false) String csvBody) {

        try {
            String content = extractContent(file, csvBody);
            InputStream is = new java.io.ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
            List<GroundTruthRecord> records = csvParserService.parseGroundTruthCsv(is);
            groundTruthRepository.saveAll(records);

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("status", "SUCCESS");
            resp.put("recordsIngested", records.size());
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to parse ground truth CSV: " + e.getMessage());
        }
    }

    private String extractContent(MultipartFile file, String csvBody) throws Exception {
        if (file != null && !file.isEmpty()) {
            return new String(file.getBytes(), StandardCharsets.UTF_8);
        } else if (csvBody != null && !csvBody.trim().isEmpty()) {
            return csvBody;
        } else {
            throw new IllegalArgumentException("No file or CSV body provided");
        }
    }

    private String calculateHash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }
}
