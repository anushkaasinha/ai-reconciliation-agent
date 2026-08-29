package com.anushka.reconagent.report;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.repository.*;
import com.anushka.reconagent.report.dto.ExceptionDetailDto;
import com.anushka.reconagent.report.dto.HumanReviewRequestDto;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReconciliationReportService {

    private final SettlementRecordRepository settlementRepository;
    private final MatchResultRepository matchResultRepository;
    private final ExceptionRepository exceptionRepository;
    private final LedgerRecordRepository ledgerRepository;
    private final HumanFeedbackRepository humanFeedbackRepository;
    private final AuditTrailService auditTrailService;
    private final ObjectMapper objectMapper;

    public ReconciliationReportService(SettlementRecordRepository settlementRepository,
                                        MatchResultRepository matchResultRepository,
                                        ExceptionRepository exceptionRepository,
                                        LedgerRecordRepository ledgerRepository,
                                        HumanFeedbackRepository humanFeedbackRepository,
                                        AuditTrailService auditTrailService,
                                        ObjectMapper objectMapper) {
        this.settlementRepository = settlementRepository;
        this.matchResultRepository = matchResultRepository;
        this.exceptionRepository = exceptionRepository;
        this.ledgerRepository = ledgerRepository;
        this.humanFeedbackRepository = humanFeedbackRepository;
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

    @Transactional
    public ExceptionDetailDto reviewException(String exceptionCode, HumanReviewRequestDto reviewDto) {
        Exception exception = exceptionRepository.findByExceptionCode(exceptionCode)
                .orElseThrow(() -> new IllegalArgumentException("Exception code not found: " + exceptionCode));

        boolean approved = "APPROVE".equalsIgnoreCase(reviewDto.getAction());
        exception.setResolved(approved);

        String reviewer = (reviewDto.getReviewer() != null && !reviewDto.getReviewer().isEmpty())
                ? reviewDto.getReviewer() : "Finance Lead";
        String feedback = reviewDto.getFeedback() != null ? reviewDto.getFeedback() : "Human decision override";

        String detail = String.format("Action: %s | Reviewer: %s | Notes: %s",
                approved ? "APPROVED" : "REJECTED", reviewer, feedback);

        auditTrailService.recordStage(exception.getSettlementId(), "HUMAN_REVIEW", approved ? "PASS" : "FAIL", detail);

        ExceptionDetailDto exceptionDetail = mapToExceptionDetail(exception);

        String patternSummary = "Settlement Amount: ₹" + exceptionDetail.getAmount() + ", Candidates: " +
                exceptionDetail.getCandidates().stream()
                        .map(c -> c.getOrderId() + "(₹" + c.getAmount() + ")")
                        .collect(Collectors.joining(", "));

        HumanFeedbackEntry feedbackEntry = new HumanFeedbackEntry(
                exceptionCode,
                exception.getSettlementId(),
                exception.getType(),
                approved ? "APPROVE" : "REJECT",
                reviewer,
                feedback,
                patternSummary
        );
        humanFeedbackRepository.save(feedbackEntry);

        if (approved && exception.getSettlementId() != null) {
            Optional<MatchResult> mrOpt = matchResultRepository.findBySettlementId(exception.getSettlementId());
            List<String> candidatesCopy = exception.getCandidateOrderIds() != null
                    ? new ArrayList<>(exception.getCandidateOrderIds()) : new ArrayList<>();

            if (mrOpt.isPresent()) {
                MatchResult mr = mrOpt.get();
                mr.setStatus(MatchStatus.AI_RESOLVED);
                mr.setReason("Human Approved (" + reviewer + "): " + feedback);
                matchResultRepository.save(mr);
            } else {
                MatchResult newMr = new MatchResult(exception.getSettlementId(), candidatesCopy,
                        MatchStatus.AI_RESOLVED, 1.0, "Human Approved (" + reviewer + "): " + feedback);
                matchResultRepository.save(newMr);
            }
        }

        exceptionRepository.save(exception);
        return mapToExceptionDetail(exception);
    }

    private ExceptionDetailDto mapToExceptionDetail(Exception exception) {
        SettlementRecord settlement = exception.getSettlementId() != null
                ? settlementRepository.findBySettlementId(exception.getSettlementId()).orElse(null)
                : null;

        BigDecimal settlementAmount = settlement != null ? settlement.getSettledAmount() : BigDecimal.ZERO;
        String settlementDate = (settlement != null && settlement.getSettlementDate() != null)
                ? settlement.getSettlementDate().format(DateTimeFormatter.ISO_LOCAL_DATE)
                : "";
        String utr = settlement != null ? settlement.getUtr() : "";

        List<ExceptionDetailDto.CandidateSummaryDto> candidateDtos = new ArrayList<>();
        BigDecimal totalCandidateAmount = BigDecimal.ZERO;

        if (exception.getCandidateOrderIds() != null) {
            for (String orderId : exception.getCandidateOrderIds()) {
                LedgerRecord ledger = ledgerRepository.findByOrderId(orderId).orElse(null);
                BigDecimal lAmount = ledger != null ? ledger.getAmount() : BigDecimal.ZERO;
                String lDate = (ledger != null && ledger.getOrderDate() != null)
                        ? ledger.getOrderDate().format(DateTimeFormatter.ISO_LOCAL_DATE)
                        : "";
                String paymentId = ledger != null ? ledger.getPaymentId() : "";

                BigDecimal diff = settlementAmount.subtract(lAmount).abs();
                totalCandidateAmount = totalCandidateAmount.add(lAmount);

                candidateDtos.add(new ExceptionDetailDto.CandidateSummaryDto(
                        orderId, paymentId, lAmount, lDate, diff
                ));
            }
        }

        BigDecimal difference = settlementAmount.subtract(totalCandidateAmount).abs();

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
            explanation = "Rule-based classifier tagged discrepancy as " + exception.getType();
        }

        String decisionPath = exception.isResolved() ? "AI_ASSISTED" : "UNRESOLVED";
        Optional<MatchResult> mrOpt = exception.getSettlementId() != null
                ? matchResultRepository.findBySettlementId(exception.getSettlementId())
                : Optional.empty();

        if (mrOpt.isPresent()) {
            decisionPath = mrOpt.get().getStatus() == MatchStatus.MATCHED ? "DETERMINISTIC" :
                    (mrOpt.get().getStatus() == MatchStatus.AI_RESOLVED ? "AI_ASSISTED" : "UNRESOLVED");
        }

        ExceptionDetailDto.EvidenceDto evidence = new ExceptionDetailDto.EvidenceDto(
                settlementAmount,
                totalCandidateAmount,
                difference,
                exception.getType() != null ? exception.getType().name() : "UNKNOWN"
        );

        return new ExceptionDetailDto(
                exception.getExceptionCode(),
                exception.getSettlementId(),
                settlementAmount,
                settlementDate,
                utr,
                exception.getType() != null ? exception.getType().name() : "UNKNOWN",
                decisionPath,
                candidateDtos,
                confidence,
                explanation,
                exception.isResolved(),
                evidence
        );
    }
}
