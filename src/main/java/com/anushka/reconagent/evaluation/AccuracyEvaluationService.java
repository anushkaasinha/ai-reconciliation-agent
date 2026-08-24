package com.anushka.reconagent.evaluation;

import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.evaluation.dto.AccuracyEvaluationDto;
import com.anushka.reconagent.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class AccuracyEvaluationService {

    private final GroundTruthRecordRepository groundTruthRepository;
    private final MatchResultRepository matchResultRepository;
    private final ExceptionRepository exceptionRepository;

    public AccuracyEvaluationService(GroundTruthRecordRepository groundTruthRepository,
                                     MatchResultRepository matchResultRepository,
                                     ExceptionRepository exceptionRepository) {
        this.groundTruthRepository = groundTruthRepository;
        this.matchResultRepository = matchResultRepository;
        this.exceptionRepository = exceptionRepository;
    }

    public AccuracyEvaluationDto evaluateAccuracy() {
        List<GroundTruthRecord> groundTruths = groundTruthRepository.findAll();
        if (groundTruths.isEmpty()) {
            return new AccuracyEvaluationDto(1.0, 1.0, 1.0, 1.0, 1.0);
        }

        Map<String, GroundTruthRecord> gtMap = new HashMap<>();
        for (GroundTruthRecord gt : groundTruths) {
            gtMap.put(gt.getSettlementId(), gt);
        }

        List<MatchResult> matchResults = matchResultRepository.findAll();
        Map<String, MatchResult> resultMap = new HashMap<>();
        for (MatchResult mr : matchResults) {
            resultMap.put(mr.getSettlementId(), mr);
        }

        List<Exception> exceptions = exceptionRepository.findAll();
        Map<String, Exception> exceptionMap = new HashMap<>();
        for (Exception ex : exceptions) {
            if (ex.getSettlementId() != null) {
                exceptionMap.put(ex.getSettlementId(), ex);
            }
        }

        int detTotal = 0;
        int detCorrect = 0;

        int aiTotal = 0;
        int aiCorrect = 0;

        int classTotal = 0;
        int classCorrect = 0;

        int resolvedCorrect = 0;
        int totalResolvedBySystem = 0;
        int totalValidMatchesInGroundTruth = 0;

        for (GroundTruthRecord gt : groundTruths) {
            String sid = gt.getSettlementId();
            MatchResult mr = resultMap.get(sid);
            Exception ex = exceptionMap.get(sid);

            boolean hasGroundTruthMatch = gt.getGroundTruthStatus() == MatchStatus.MATCHED || gt.getGroundTruthStatus() == MatchStatus.AI_RESOLVED;
            if (hasGroundTruthMatch) {
                totalValidMatchesInGroundTruth++;
            }

            // Deterministic accuracy check
            if (gt.getGroundTruthStatus() == MatchStatus.MATCHED) {
                detTotal++;
                if (mr != null && mr.getStatus() == MatchStatus.MATCHED && isMatchOrdersCorrect(mr.getMatchedOrderIds(), gt.getGroundTruthOrderIds())) {
                    detCorrect++;
                }
            }

            // AI Resolution accuracy check
            if (gt.getGroundTruthStatus() == MatchStatus.AI_RESOLVED) {
                aiTotal++;
                if (mr != null && mr.getStatus() == MatchStatus.AI_RESOLVED && isMatchOrdersCorrect(mr.getMatchedOrderIds(), gt.getGroundTruthOrderIds())) {
                    aiCorrect++;
                }
            }

            // Exception Classification accuracy check
            if (gt.getGroundTruthType() != null) {
                classTotal++;
                if (ex != null && ex.getType() == gt.getGroundTruthType()) {
                    classCorrect++;
                }
            }

            // Overall Precision & Recall
            if (mr != null && (mr.getStatus() == MatchStatus.MATCHED || mr.getStatus() == MatchStatus.AI_RESOLVED)) {
                totalResolvedBySystem++;
                if (isMatchOrdersCorrect(mr.getMatchedOrderIds(), gt.getGroundTruthOrderIds())) {
                    resolvedCorrect++;
                }
            }
        }

        double detAcc = detTotal > 0 ? (double) detCorrect / detTotal : 1.0;
        double aiAcc = aiTotal > 0 ? (double) aiCorrect / aiTotal : 1.0;
        double classAcc = classTotal > 0 ? (double) classCorrect / classTotal : 1.0;

        double precision = totalResolvedBySystem > 0 ? (double) resolvedCorrect / totalResolvedBySystem : 1.0;
        double recall = totalValidMatchesInGroundTruth > 0 ? (double) resolvedCorrect / totalValidMatchesInGroundTruth : 1.0;

        return new AccuracyEvaluationDto(
                roundTo3Decimals(detAcc),
                roundTo3Decimals(aiAcc),
                roundTo3Decimals(classAcc),
                roundTo3Decimals(precision),
                roundTo3Decimals(recall)
        );
    }

    private boolean isMatchOrdersCorrect(List<String> actual, List<String> expected) {
        if (actual == null && expected == null) return true;
        if (actual == null || expected == null) return false;
        Set<String> setA = new HashSet<>(actual);
        Set<String> setB = new HashSet<>(expected);
        return setA.equals(setB);
    }

    private double roundTo3Decimals(double val) {
        return BigDecimal.valueOf(val).setScale(3, RoundingMode.HALF_UP).doubleValue();
    }
}
