package com.anushka.reconagent.qa;

import com.anushka.reconagent.audit.AuditTrailService;
import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.qa.dto.QaResponseDto;
import com.anushka.reconagent.repository.ExceptionRepository;
import com.anushka.reconagent.repository.MatchResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class QaServiceTest {

    private QaService qaService;
    private MatchResultRepository matchRepo;
    private ExceptionRepository exceptionRepo;

    @BeforeEach
    void setUp() {
        matchRepo = Mockito.mock(MatchResultRepository.class);
        exceptionRepo = Mockito.mock(ExceptionRepository.class);
        AuditTrailService auditService = Mockito.mock(AuditTrailService.class);

        qaService = new QaService(matchRepo, exceptionRepo, auditService);
    }

    @Test
    void testAnswerQuestionForSettlement() {
        MatchResult mr = new MatchResult("SET_4521", Collections.singletonList("ORD_1042"), MatchStatus.MATCHED, 1.0, "Exact reference match");
        when(matchRepo.findBySettlementId("SET_4521")).thenReturn(Optional.of(mr));

        QaResponseDto response = qaService.answerQuestion("Why wasn't SET_4521 reconciled?");

        assertNotNull(response);
        assertEquals("SET_4521", response.getRecordId());
        assertEquals("MATCHED", response.getStatus());
        assertTrue(response.getAnswer().contains("MATCHED"));
    }

    @Test
    void testAnswerQuestionInvalidQuery() {
        QaResponseDto response = qaService.answerQuestion("Hello assistant");
        assertEquals("NOT_FOUND", response.getStatus());
    }
}
