package com.anushka.reconagent.qa;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.qa.dto.QaResponseDto;
import com.anushka.reconagent.repository.ExceptionRepository;
import com.anushka.reconagent.repository.MatchResultRepository;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class QaService {

    private final MatchResultRepository matchResultRepository;
    private final ExceptionRepository exceptionRepository;
    private final AuditTrailService auditTrailService;

    private static final Pattern ID_PATTERN = Pattern.compile("(ORD_[A-Za-z0-9_]+|SET_[A-Za-z0-9_]+|EX-[0-9]+)", Pattern.CASE_INSENSITIVE);

    public QaService(MatchResultRepository matchResultRepository,
                     ExceptionRepository exceptionRepository,
                     AuditTrailService auditTrailService) {
        this.matchResultRepository = matchResultRepository;
        this.exceptionRepository = exceptionRepository;
        this.auditTrailService = auditTrailService;
    }

    public QaResponseDto answerQuestion(String question) {
        if (question == null || question.trim().isEmpty()) {
            return new QaResponseDto(question, null, "INVALID", "Please provide a non-empty question string.", 0.0, Collections.emptyList());
        }

        Matcher matcher = ID_PATTERN.matcher(question);
        String targetId = matcher.find() ? matcher.group(1).toUpperCase() : null;

        if (targetId == null) {
            return new QaResponseDto(
                    question,
                    null,
                    "NOT_FOUND",
                    "Could not extract a valid Settlement ID (e.g. SET_4521), Order ID (e.g. ORD_1042), or Exception Code (e.g. EX-009) from the question.",
                    0.0,
                    Collections.emptyList()
            );
        }

        // 1. Try finding exception code
        if (targetId.startsWith("EX-")) {
            Optional<Exception> exOpt = exceptionRepository.findByExceptionCode(targetId);
            if (exOpt.isPresent()) {
                Exception ex = exOpt.get();
                List<AuditTrailEntry> audit = auditTrailService.getAuditTrailForSettlement(ex.getSettlementId());
                Optional<MatchResult> mrOpt = matchResultRepository.findBySettlementId(ex.getSettlementId());
                String status = mrOpt.map(m -> m.getStatus().name()).orElse("UNRESOLVED");
                String reason = mrOpt.map(MatchResult::getReason).orElse("Exception is currently unresolved.");
                Double confidence = mrOpt.map(MatchResult::getConfidence).orElse(0.0);

                return new QaResponseDto(
                        question,
                        targetId,
                        status,
                        String.format("Exception %s (Settlement %s, Type %s): %s", targetId, ex.getSettlementId(), ex.getType(), reason),
                        confidence,
                        audit
                );
            }
        }

        // 2. Try finding settlement ID
        Optional<MatchResult> mrOpt = matchResultRepository.findBySettlementId(targetId);
        if (mrOpt.isPresent()) {
            MatchResult mr = mrOpt.get();
            List<AuditTrailEntry> audit = auditTrailService.getAuditTrailForSettlement(targetId);
            return new QaResponseDto(
                    question,
                    targetId,
                    mr.getStatus().name(),
                    String.format("Settlement %s status is %s: %s", targetId, mr.getStatus(), mr.getReason()),
                    mr.getConfidence(),
                    audit
            );
        }

        // 3. Try finding order ID inside match results
        for (MatchResult mr : matchResultRepository.findAll()) {
            if (mr.getMatchedOrderIds() != null && mr.getMatchedOrderIds().stream().anyMatch(o -> o.equalsIgnoreCase(targetId))) {
                List<AuditTrailEntry> audit = auditTrailService.getAuditTrailForSettlement(mr.getSettlementId());
                return new QaResponseDto(
                        question,
                        targetId,
                        mr.getStatus().name(),
                        String.format("Order %s was reconciled against Settlement %s (Status: %s): %s",
                                targetId, mr.getSettlementId(), mr.getStatus(), mr.getReason()),
                        mr.getConfidence(),
                        audit
                );
            }
        }

        // 4. Try finding inside unmatched exceptions candidate order IDs
        for (Exception ex : exceptionRepository.findAll()) {
            if (ex.getCandidateOrderIds() != null && ex.getCandidateOrderIds().stream().anyMatch(o -> o.equalsIgnoreCase(targetId))) {
                List<AuditTrailEntry> audit = auditTrailService.getAuditTrailForSettlement(ex.getSettlementId());
                return new QaResponseDto(
                        question,
                        targetId,
                        ex.isResolved() ? "AI_RESOLVED" : "UNRESOLVED",
                        String.format("Order %s was identified as candidate for Settlement %s (Type: %s).",
                                targetId, ex.getSettlementId(), ex.getType()),
                        0.5,
                        audit
                );
            }
        }

        return new QaResponseDto(
                question,
                targetId,
                "UNRESOLVED",
                String.format("Record %s was not reconciled or found in current batch results.", targetId),
                0.0,
                Collections.emptyList()
        );
    }
}
