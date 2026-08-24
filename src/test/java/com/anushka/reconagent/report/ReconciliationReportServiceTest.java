package com.anushka.reconagent.report;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.report.dto.ExceptionDetailDto;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import com.anushka.reconagent.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ReconciliationReportServiceTest {

    private ReconciliationReportService reportService;
    private SettlementRecordRepository settlementRepo;
    private MatchResultRepository matchResultRepo;
    private ExceptionRepository exceptionRepo;
    private LedgerRecordRepository ledgerRepo;

    @BeforeEach
    void setUp() {
        settlementRepo = Mockito.mock(SettlementRecordRepository.class);
        matchResultRepo = Mockito.mock(MatchResultRepository.class);
        exceptionRepo = Mockito.mock(ExceptionRepository.class);
        ledgerRepo = Mockito.mock(LedgerRecordRepository.class);
        AuditTrailService auditService = Mockito.mock(AuditTrailService.class);
        ObjectMapper objectMapper = new ObjectMapper();

        reportService = new ReconciliationReportService(settlementRepo, matchResultRepo, exceptionRepo, ledgerRepo, auditService, objectMapper);
    }

    @Test
    void testGetSummary() {
        when(settlementRepo.count()).thenReturn(100L);
        when(matchResultRepo.findByStatus(MatchStatus.MATCHED)).thenReturn(Collections.nCopies(80, new MatchResult()));
        when(matchResultRepo.findByStatus(MatchStatus.AI_RESOLVED)).thenReturn(Collections.nCopies(10, new MatchResult()));
        when(exceptionRepo.findByResolved(false)).thenReturn(Collections.nCopies(10, new Exception()));

        ReconciliationSummaryDto summary = reportService.getSummary();

        assertEquals(100L, summary.getTotalRecords());
        assertEquals(80L, summary.getMatched());
        assertEquals(10L, summary.getAiResolved());
        assertEquals(10L, summary.getExceptions());
        assertEquals(90.0, summary.getMatchRatePercent());
    }
}
