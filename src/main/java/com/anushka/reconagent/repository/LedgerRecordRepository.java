package com.anushka.reconagent.repository;

import com.anushka.reconagent.domain.LedgerRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LedgerRecordRepository extends JpaRepository<LedgerRecord, Long> {
    Optional<LedgerRecord> findByOrderId(String orderId);
    List<LedgerRecord> findByPaymentId(String paymentId);
}
