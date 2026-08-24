package com.anushka.reconagent.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@ConfigurationProperties(prefix = "reconciliation")
public class ReconciliationProperties {

    private int dateWindowDays = 3;
    private BigDecimal roundingTolerance = new BigDecimal("1.00");
    private int splitSettlementMaxCandidates = 4;

    public int getDateWindowDays() { return dateWindowDays; }
    public void setDateWindowDays(int dateWindowDays) { this.dateWindowDays = dateWindowDays; }

    public BigDecimal getRoundingTolerance() { return roundingTolerance; }
    public void setRoundingTolerance(BigDecimal roundingTolerance) { this.roundingTolerance = roundingTolerance; }

    public int getSplitSettlementMaxCandidates() { return splitSettlementMaxCandidates; }
    public void setSplitSettlementMaxCandidates(int splitSettlementMaxCandidates) { this.splitSettlementMaxCandidates = splitSettlementMaxCandidates; }
}
