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
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class ReconciliationReportServiceTest {

    private ReconciliationReportService reportService;
    private SettlementRecordRepository settlementRepo;
    private MatchResultRepository matchRepo;
    private ExceptionRepository exceptionRepo;
    private LedgerRecordRepository ledgerRepo;
    private HumanFeedbackRepository feedbackRepo;
    private AuditTrailService auditTrailService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        settlementRepo = Mockito.mock(SettlementRecordRepository.class);
        matchRepo = Mockito.mock(MatchResultRepository.class);
        exceptionRepo = Mockito.mock(ExceptionRepository.class);
        ledgerRepo = Mockito.mock(LedgerRecordRepository.class);
        feedbackRepo = Mockito.mock(HumanFeedbackRepository.class);
        auditTrailService = Mockito.mock(AuditTrailService.class);
        objectMapper = new ObjectMapper();

        reportService = new ReconciliationReportService(
                settlementRepo, matchRepo, exceptionRepo, ledgerRepo, feedbackRepo, auditTrailService, objectMapper
        );
    }

    @Test
    void testGetSummary() {
        when(settlementRepo.count()).thenReturn(10L);
        when(matchRepo.findByStatus(MatchStatus.MATCHED)).thenReturn(Collections.nCopies(7, new MatchResult()));
        when(matchRepo.findByStatus(MatchStatus.AI_RESOLVED)).thenReturn(Collections.nCopies(2, new MatchResult()));
        when(exceptionRepo.findByResolved(false)).thenReturn(Collections.nCopies(1, new Exception()));

        ReconciliationSummaryDto summary = reportService.getSummary();

        assertNotNull(summary);
        assertEquals(10, summary.getTotalRecords());
        assertEquals(7, summary.getMatched());
        assertEquals(2, summary.getAiResolved());
        assertEquals(1, summary.getExceptions());
        assertEquals(90.0, summary.getMatchRatePercent());
    }

    @Test
    void testGetExceptionDetail() {
        Exception exception = new Exception("EX_001", "SET_001", ExceptionType.SPLIT_SETTLEMENT, Collections.singletonList("ORD_001"), false, null);
        when(exceptionRepo.findByExceptionCode("EX_001")).thenReturn(Optional.of(exception));

        SettlementRecord settlement = new SettlementRecord("SET_001", "UTR_1", TransactionType.PAYMENT, new BigDecimal("1000.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("1000.00"), LocalDate.now());
        when(settlementRepo.findBySettlementId("SET_001")).thenReturn(Optional.of(settlement));

        LedgerRecord ledger = new LedgerRecord("ORD_001", "pay_001", "Customer", new BigDecimal("1000.00"), LocalDate.now());
        when(ledgerRepo.findByOrderId("ORD_001")).thenReturn(Optional.of(ledger));

        ExceptionDetailDto detail = reportService.getExceptionDetail("EX_001");

        assertNotNull(detail);
        assertEquals("EX_001", detail.getExceptionCode());
        assertEquals("SET_001", detail.getSettlementId());
        assertEquals(1, detail.getCandidates().size());
        assertEquals("ORD_001", detail.getCandidates().get(0).getOrderId());
    }
}
