package com.anushka.reconagent.report;

import com.anushka.reconagent.domain.AuditTrailEntry;
import com.anushka.reconagent.report.dto.ExceptionDetailDto;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/report")
@Tag(name = "Reports", description = "Endpoints for reconciliation summaries, exception details, and audit trails")
public class ReportController {

    private final ReconciliationReportService reportService;

    public ReportController(ReconciliationReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get reconciliation summary metrics (total, matched, aiResolved, exceptions, matchRatePercent)")
    public ResponseEntity<ReconciliationSummaryDto> getSummary() {
        return ResponseEntity.ok(reportService.getSummary());
    }

    @GetMapping("/exceptions")
    @Operation(summary = "Get all reconciliation exceptions")
    public ResponseEntity<List<ExceptionDetailDto>> getAllExceptions() {
        return ResponseEntity.ok(reportService.getAllExceptions());
    }

    @GetMapping("/exceptions/{code}")
    @Operation(summary = "Get single exception detail by exception code (e.g. EX-009)")
    public ResponseEntity<ExceptionDetailDto> getExceptionDetail(@PathVariable("code") String code) {
        return ResponseEntity.ok(reportService.getExceptionDetail(code));
    }

    @GetMapping("/exceptions/{code}/audit")
    @Operation(summary = "Get full stage-by-stage audit trail entries for a specific exception")
    public ResponseEntity<List<AuditTrailEntry>> getExceptionAudit(@PathVariable("code") String code) {
        return ResponseEntity.ok(reportService.getAuditTrail(code));
    }
}
