package com.anushka.reconagent.orchestration.dto;

import com.anushka.reconagent.domain.DemoScenario;

public class ReconciliationRunRequestDto {

    private DemoScenario testScenario;

    public ReconciliationRunRequestDto() {}

    public ReconciliationRunRequestDto(DemoScenario testScenario) {
        this.testScenario = testScenario;
    }

    public DemoScenario getTestScenario() { return testScenario; }
    public void setTestScenario(DemoScenario testScenario) { this.testScenario = testScenario; }
}
