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
    private AnthropicConfig anthropic = new AnthropicConfig();

    public int getDateWindowDays() { return dateWindowDays; }
    public void setDateWindowDays(int dateWindowDays) { this.dateWindowDays = dateWindowDays; }

    public BigDecimal getRoundingTolerance() { return roundingTolerance; }
    public void setRoundingTolerance(BigDecimal roundingTolerance) { this.roundingTolerance = roundingTolerance; }

    public int getSplitSettlementMaxCandidates() { return splitSettlementMaxCandidates; }
    public void setSplitSettlementMaxCandidates(int splitSettlementMaxCandidates) { this.splitSettlementMaxCandidates = splitSettlementMaxCandidates; }

    public AnthropicConfig getAnthropic() { return anthropic; }
    public void setAnthropic(AnthropicConfig anthropic) { this.anthropic = anthropic; }

    public static class AnthropicConfig {
        private String apiKey = "MOCK_KEY";
        private String baseUrl = "https://api.anthropic.com";
        private String model = "claude-3-5-sonnet-20241022";
        private int maxTokens = 1000;

        public String getApiKey() {
            String envKey = System.getenv("ANTHROPIC_API_KEY");
            if (envKey != null && !envKey.trim().isEmpty()) {
                return envKey.trim();
            }
            return apiKey;
        }

        public void setApiKey(String apiKey) { this.apiKey = apiKey; }

        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }

        public int getMaxTokens() { return maxTokens; }
        public void setMaxTokens(int maxTokens) { this.maxTokens = maxTokens; }
    }
}
