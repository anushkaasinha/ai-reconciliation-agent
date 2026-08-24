package com.anushka.reconagent.exceptions;

import com.anushka.reconagent.domain.ExceptionType;
import com.anushka.reconagent.domain.LedgerRecord;

import java.util.List;

public class ClassifierResult {

    private final ExceptionType type;
    private final List<LedgerRecord> candidates;
    private final String detail;

    public ClassifierResult(ExceptionType type, List<LedgerRecord> candidates, String detail) {
        this.type = type;
        this.candidates = candidates;
        this.detail = detail;
    }

    public ExceptionType getType() { return type; }
    public List<LedgerRecord> getCandidates() { return candidates; }
    public String getDetail() { return detail; }
}
