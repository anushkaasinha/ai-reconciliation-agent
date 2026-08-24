package com.anushka.reconagent.repository;

import com.anushka.reconagent.domain.IngestedBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IngestedBatchRepository extends JpaRepository<IngestedBatch, String> {
    Optional<IngestedBatch> findByFileHash(String fileHash);
}
