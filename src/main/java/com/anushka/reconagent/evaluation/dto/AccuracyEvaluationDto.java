package com.anushka.reconagent.evaluation.dto;

public class AccuracyEvaluationDto {

    private double deterministicAccuracy;
    private double aiResolutionAccuracy;
    private double exceptionClassificationAccuracy;
    private double overallPrecision;
    private double overallRecall;

    public AccuracyEvaluationDto() {}

    public AccuracyEvaluationDto(double deterministicAccuracy, double aiResolutionAccuracy,
                                 double exceptionClassificationAccuracy, double overallPrecision, double overallRecall) {
        this.deterministicAccuracy = deterministicAccuracy;
        this.aiResolutionAccuracy = aiResolutionAccuracy;
        this.exceptionClassificationAccuracy = exceptionClassificationAccuracy;
        this.overallPrecision = overallPrecision;
        this.overallRecall = overallRecall;
    }

    public double getDeterministicAccuracy() { return deterministicAccuracy; }
    public void setDeterministicAccuracy(double deterministicAccuracy) { this.deterministicAccuracy = deterministicAccuracy; }

    public double getAiResolutionAccuracy() { return aiResolutionAccuracy; }
    public void setAiResolutionAccuracy(double aiResolutionAccuracy) { this.aiResolutionAccuracy = aiResolutionAccuracy; }

    public double getExceptionClassificationAccuracy() { return exceptionClassificationAccuracy; }
    public void setExceptionClassificationAccuracy(double exceptionClassificationAccuracy) { this.exceptionClassificationAccuracy = exceptionClassificationAccuracy; }

    public double getOverallPrecision() { return overallPrecision; }
    public void setOverallPrecision(double overallPrecision) { this.overallPrecision = overallPrecision; }

    public double getOverallRecall() { return overallRecall; }
    public void setOverallRecall(double overallRecall) { this.overallRecall = overallRecall; }
}
