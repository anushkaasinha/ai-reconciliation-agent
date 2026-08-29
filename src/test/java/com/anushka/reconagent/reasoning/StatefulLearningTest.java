package com.anushka.reconagent.reasoning;

import com.anushka.reconagent.domain.*;
import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.report.ReconciliationReportService;
import com.anushka.reconagent.report.dto.HumanReviewRequestDto;
import com.anushka.reconagent.repository.ExceptionRepository;
import com.anushka.reconagent.repository.HumanFeedbackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class StatefulLearningTest {

    @Autowired
    private ReconciliationReportService reportService;

    @Autowired
    private ExceptionRepository exceptionRepository;

    @Autowired
    private HumanFeedbackRepository feedbackRepository;

    @Autowired
    private LlmReasoningService llmReasoningService;

    @BeforeEach
    void setUp() {
        feedbackRepository.deleteAll();
        exceptionRepository.deleteAll();
    }

    @Test
    void testHumanFeedbackPersistedAndInjectedIntoPrompt() {
        Exception ex = new Exception("EX_LEARN_001", "SET_LEARN_001", ExceptionType.SPLIT_SETTLEMENT);
        exceptionRepository.save(ex);

        HumanReviewRequestDto review = new HumanReviewRequestDto("APPROVE", "Lead Auditor", "Approved 2-way split settlement");
        reportService.reviewException("EX_LEARN_001", review);

        List<HumanFeedbackEntry> feedbackList = feedbackRepository.findByExceptionTypeOrderByTimestampDesc(ExceptionType.SPLIT_SETTLEMENT);
        assertEquals(1, feedbackList.size(), "Human feedback entry should be persisted");
        assertEquals("APPROVE", feedbackList.get(0).getAction());
        assertEquals("Lead Auditor", feedbackList.get(0).getReviewer());

        SettlementRecord settlement = new SettlementRecord("SET_LEARN_002", "UTR_LEARN", TransactionType.PAYMENT, new BigDecimal("1000"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("1000"), LocalDate.now());
        Exception ex2 = new Exception("EX_LEARN_002", "SET_LEARN_002", ExceptionType.SPLIT_SETTLEMENT);
        LedgerRecord candidate = new LedgerRecord("ORD_LEARN_1", "pay_l1", "Cust L1", new BigDecimal("1000"), LocalDate.now());

        String prompt = llmReasoningService.buildPrompt(ex2, settlement, Collections.singletonList(candidate));

        assertTrue(prompt.contains("HISTORICAL HUMAN INTERVENTION RESOLUTIONS (FEW-SHOT LEARNING MEMORY)"),
                "Prompt must contain few-shot human feedback learning memory block");
        assertTrue(prompt.contains("Lead Auditor"), "Prompt must include past human reviewer details");
    }
}
