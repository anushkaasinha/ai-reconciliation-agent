package com.anushka.reconagent.evaluation;

import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.evaluation.dto.AccuracyEvaluationDto;
import com.anushka.reconagent.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class AccuracyEvaluationServiceTest {

    private AccuracyEvaluationService evaluationService;
    private GroundTruthRecordRepository gtRepo;
    private MatchResultRepository matchRepo;
    private ExceptionRepository exceptionRepo;

    @BeforeEach
    void setUp() {
        gtRepo = Mockito.mock(GroundTruthRecordRepository.class);
        matchRepo = Mockito.mock(MatchResultRepository.class);
        exceptionRepo = Mockito.mock(ExceptionRepository.class);

        evaluationService = new AccuracyEvaluationService(gtRepo, matchRepo, exceptionRepo);
    }

    @Test
    void testEvaluateAccuracy() {
        GroundTruthRecord gt1 = new GroundTruthRecord("SET_1", null, Collections.singletonList("ORD_1"), MatchStatus.MATCHED);
        GroundTruthRecord gt2 = new GroundTruthRecord("SET_2", ExceptionType.SPLIT_SETTLEMENT, Arrays.asList("ORD_2", "ORD_3"), MatchStatus.AI_RESOLVED);

        MatchResult m1 = new MatchResult("SET_1", Collections.singletonList("ORD_1"), MatchStatus.MATCHED, 1.0, "Exact match");
        MatchResult m2 = new MatchResult("SET_2", Arrays.asList("ORD_2", "ORD_3"), MatchStatus.AI_RESOLVED, 0.94, "AI split match");

        when(gtRepo.findAll()).thenReturn(Arrays.asList(gt1, gt2));
        when(matchRepo.findAll()).thenReturn(Arrays.asList(m1, m2));
        when(exceptionRepo.findAll()).thenReturn(Collections.emptyList());

        AccuracyEvaluationDto dto = evaluationService.evaluateAccuracy();

        assertEquals(1.0, dto.getDeterministicAccuracy());
        assertEquals(1.0, dto.getAiResolutionAccuracy());
        assertEquals(1.0, dto.getOverallPrecision());
        assertEquals(1.0, dto.getOverallRecall());
    }
}
