package com.anushka.reconagent.repository;

import com.anushka.reconagent.domain.ExceptionType;
import com.anushka.reconagent.domain.HumanFeedbackEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HumanFeedbackRepository extends JpaRepository<HumanFeedbackEntry, Long> {
    List<HumanFeedbackEntry> findByExceptionTypeOrderByTimestampDesc(ExceptionType exceptionType);
    List<HumanFeedbackEntry> findTop5ByOrderByTimestampDesc();
}
