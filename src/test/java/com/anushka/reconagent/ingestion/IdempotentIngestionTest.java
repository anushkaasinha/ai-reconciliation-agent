package com.anushka.reconagent.ingestion;

import com.anushka.reconagent.repository.IngestedBatchRepository;
import com.anushka.reconagent.repository.SettlementRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class IdempotentIngestionTest {

    @Autowired
    private CsvUploadController uploadController;

    @Autowired
    private IngestedBatchRepository batchRepository;

    @Autowired
    private SettlementRecordRepository settlementRepository;

    @BeforeEach
    void setUp() {
        batchRepository.deleteAll();
        settlementRepository.deleteAll();
    }

    @Test
    void testIdempotentUploadReturnsConflictOnSecondSubmission() {
        String csvContent = "settlement_id,utr,type,gross_amount,fee,tax,settled_amount,date\n" +
                "SET_IDEM_001,UTR_IDEM_001,PAYMENT,1000.00,20.00,3.60,976.40,2026-08-10\n";

        ResponseEntity<?> response1 = uploadController.uploadSettlements(null, csvContent);
        assertEquals(HttpStatus.OK, response1.getStatusCode());

        ResponseEntity<?> response2 = uploadController.uploadSettlements(null, csvContent);
        assertEquals(HttpStatus.CONFLICT, response2.getStatusCode());

        Map<?, ?> body = (Map<?, ?>) response2.getBody();
        assertNotNull(body);
        assertEquals("DUPLICATE_BATCH", body.get("status"));
    }
}
