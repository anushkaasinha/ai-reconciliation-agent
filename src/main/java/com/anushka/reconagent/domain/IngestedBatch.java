package com.anushka.reconagent.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "ingested_batches")
public class IngestedBatch {

    @Id
    private String batchId;

    private String fileHash;

    private int recordCount;

    private LocalDateTime ingestedAt;

    public IngestedBatch() {}

    public IngestedBatch(String batchId, String fileHash, int recordCount) {
        this.batchId = batchId;
        this.fileHash = fileHash;
        this.recordCount = recordCount;
        this.ingestedAt = LocalDateTime.now();
    }

    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }

    public String getFileHash() { return fileHash; }
    public void setFileHash(String fileHash) { this.fileHash = fileHash; }

    public int getRecordCount() { return recordCount; }
    public void setRecordCount(int recordCount) { this.recordCount = recordCount; }

    public LocalDateTime getIngestedAt() { return ingestedAt; }
    public void setIngestedAt(LocalDateTime ingestedAt) { this.ingestedAt = ingestedAt; }
}
