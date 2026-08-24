package com.anushka.reconagent.report;

import com.anushka.reconagent.domain.AuditTrailEntry;
import com.anushka.reconagent.report.dto.ExceptionDetailDto;
import com.anushka.reconagent.report.dto.HumanReviewRequestDto;
import com.anushka.reconagent.report.dto.ReconciliationSummaryDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/report")
@Tag(name = "Reporting & Audit", description = "Endpoints for reconciliation summaries, exceptions, and audit logs")
public class ReportController {

    private final ReconciliationReportService reportService;

    public ReportController(ReconciliationReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get overall reconciliation summary metrics")
    public ResponseEntity<ReconciliationSummaryDto> getSummary() {
        return ResponseEntity.ok(reportService.getSummary());
    }

    @GetMapping("/exceptions")
    @Operation(summary = "Get list of all reconciliation exceptions")
    public ResponseEntity<List<ExceptionDetailDto>> getAllExceptions() {
        return ResponseEntity.ok(reportService.getAllExceptions());
    }

    @GetMapping("/exceptions/{code}")
    @Operation(summary = "Get details of a specific exception code (e.g. EX-001)")
    public ResponseEntity<ExceptionDetailDto> getExceptionDetail(@PathVariable("code") String code) {
        return ResponseEntity.ok(reportService.getExceptionDetail(code));
    }

    @GetMapping("/exceptions/{code}/audit")
    @Operation(summary = "Get complete stage-by-stage audit trail for a settlement exception")
    public ResponseEntity<List<AuditTrailEntry>> getAuditTrail(@PathVariable("code") String code) {
        return ResponseEntity.ok(reportService.getAuditTrail(code));
    }

    @PostMapping("/exceptions/{code}/review")
    @Operation(summary = "Human-in-the-loop review workflow (Approve or Reject AI recommendation)")
    public ResponseEntity<ExceptionDetailDto> reviewException(
            @PathVariable("code") String code,
            @RequestBody HumanReviewRequestDto reviewDto) {
        return ResponseEntity.ok(reportService.reviewException(code, reviewDto));
    }
}
