package com.anushka.reconagent.qa;

import com.anushka.reconagent.qa.dto.QaResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Finance Q&A", description = "Retrieval-only endpoint for answering questions about reconciled records")
public class QaController {

    private final QaService qaService;

    public QaController(QaService qaService) {
        this.qaService = qaService;
    }

    @GetMapping("/qa")
    @Operation(summary = "Finance Q&A retrieval endpoint (e.g., 'Why wasn't ORD_4521 reconciled?')")
    public ResponseEntity<QaResponseDto> askQuestion(@RequestParam("question") String question) {
        return ResponseEntity.ok(qaService.answerQuestion(question));
    }
}
