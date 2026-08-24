package com.anushka.reconagent.report;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.repository.*;
import com.anushka.reconagent.report.dto.ExceptionDetailDto;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReconciliationReportService {

    private final SettlementRecordRepository settlementRepository;
    private final MatchResultRepository matchResultRepository;
    private final ExceptionRepository exceptionRepository;
    private final LedgerRecordRepository ledgerRepository;
    private final AuditTrailService auditTrailService;
    private final ObjectMapper objectMapper;

    public ReconciliationReportService(SettlementRecordRepository settlementRepository,
                                        MatchResultRepository matchResultRepository,
                                        ExceptionRepository exceptionRepository,
                                        LedgerRecordRepository ledgerRepository,
                                        AuditTrailService auditTrailService,
                                        ObjectMapper objectMapper) {
        this.settlementRepository = settlementRepository;
        this.matchResultRepository = matchResultRepository;
        this.exceptionRepository = exceptionRepository;
        this.ledgerRepository = ledgerRepository;
        this.auditTrailService = auditTrailService;
        this.objectMapper = objectMapper;
    }

    public ReconciliationSummaryDto getSummary() {
        long totalSettlements = settlementRepository.count();
        long matched = matchResultRepository.findByStatus(MatchStatus.MATCHED).size();
        long aiResolved = matchResultRepository.findByStatus(MatchStatus.AI_RESOLVED).size();
        long unresolvedExceptions = exceptionRepository.findByResolved(false).size();

        double matchRate = totalSettlements > 0
                ? ((double) (matched + aiResolved) / totalSettlements) * 100.0
                : 0.0;

        matchRate = BigDecimal.valueOf(matchRate).setScale(1, RoundingMode.HALF_UP).doubleValue();

        return new ReconciliationSummaryDto(totalSettlements, matched, aiResolved, unresolvedExceptions, matchRate);
    }

    public List<ExceptionDetailDto> getAllExceptions() {
        return exceptionRepository.findAll().stream()
                .map(this::mapToExceptionDetail)
                .collect(Collectors.toList());
    }

    public ExceptionDetailDto getExceptionDetail(String exceptionCode) {
        Exception exception = exceptionRepository.findByExceptionCode(exceptionCode)
                .orElseThrow(() -> new IllegalArgumentException("Exception code not found: " + exceptionCode));
        return mapToExceptionDetail(exception);
    }

    public List<AuditTrailEntry> getAuditTrail(String exceptionCode) {
        Exception exception = exceptionRepository.findByExceptionCode(exceptionCode)
                .orElseThrow(() -> new IllegalArgumentException("Exception code not found: " + exceptionCode));
        return auditTrailService.getAuditTrailForSettlement(exception.getSettlementId());
    }

    private ExceptionDetailDto mapToExceptionDetail(Exception exception) {
        SettlementRecord settlement = exception.getSettlementId() != null
                ? settlementRepository.findBySettlementId(exception.getSettlementId()).orElse(null)
                : null;

        BigDecimal amount = settlement != null ? settlement.getSettledAmount() : BigDecimal.ZERO;

        List<ExceptionDetailDto.CandidateSummaryDto> candidateDtos = new ArrayList<>();
        if (exception.getCandidateOrderIds() != null) {
            for (String orderId : exception.getCandidateOrderIds()) {
                LedgerRecord ledger = ledgerRepository.findByOrderId(orderId).orElse(null);
                candidateDtos.add(new ExceptionDetailDto.CandidateSummaryDto(
                        orderId,
                        ledger != null ? ledger.getAmount() : BigDecimal.ZERO
                ));
            }
        }

        Double confidence = null;
        String explanation = null;

        if (exception.getLlmDecision() != null && !exception.getLlmDecision().isEmpty()) {
            try {
                JsonNode root = objectMapper.readTree(exception.getLlmDecision());
                if (root.has("confidence")) {
                    confidence = root.get("confidence").asDouble();
                }
                if (root.has("reason")) {
                    explanation = root.get("reason").asText();
                }
            } catch (java.lang.Exception ignored) {}
        }

        if (explanation == null) {
            explanation = "Rule-based classifier tagged this discrepancy as " + exception.getType();
        }

        return new ExceptionDetailDto(
                exception.getExceptionCode(),
                exception.getSettlementId(),
                amount,
                exception.getType() != null ? exception.getType().name() : "UNKNOWN",
                candidateDtos,
                confidence,
                explanation,
                exception.isResolved()
        );
    }
}
