package com.anushka.reconagent.repository;

import com.anushka.reconagent.domain.Exception;
import com.anushka.reconagent.domain.ExceptionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExceptionRepository extends JpaRepository<Exception, Long> {
    Optional<Exception> findByExceptionCode(String exceptionCode);
    Optional<Exception> findBySettlementId(String settlementId);
    List<Exception> findByType(ExceptionType type);
    List<Exception> findByResolved(boolean resolved);
}
