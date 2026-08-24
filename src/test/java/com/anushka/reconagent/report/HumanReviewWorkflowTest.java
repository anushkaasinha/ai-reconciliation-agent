package com.anushka.reconagent.report;

import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.domain.ExceptionType;
import com.anushka.reconagent.report.dto.ExceptionDetailDto;
import com.anushka.reconagent.report.dto.HumanReviewRequestDto;
import com.anushka.reconagent.repository.ExceptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class HumanReviewWorkflowTest {

    @Autowired
    private ReconciliationReportService reportService;

    @Autowired
    private ExceptionRepository exceptionRepository;

    @BeforeEach
    void setUp() {
        exceptionRepository.deleteAll();
    }

    @Test
    void testHumanApproveActionUpdatesExceptionStateAndAudit() {
        Exception ex = new Exception("EX_REV_001", "SET_REV_001", ExceptionType.ORPHAN_SETTLEMENT);
        exceptionRepository.save(ex);

        HumanReviewRequestDto review = new HumanReviewRequestDto("APPROVE", "Senior Finance Lead", "Manual approval after verifying bank statement");
        ExceptionDetailDto updated = reportService.reviewException("EX_REV_001", review);

        assertNotNull(updated);
        assertTrue(updated.isResolved());
        assertEquals("AI_ASSISTED", updated.getDecisionPath());
    }
}
