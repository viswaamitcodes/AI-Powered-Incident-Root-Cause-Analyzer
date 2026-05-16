package com.mphasis.incident.model;

import java.time.LocalDateTime;

public class IncidentResponse {
    private String incidentId;
    private String severity;
    private String logAnalysis;
    private String metricCorrelation;
    private String rootCause;
    private String recommendedActions;
    private String llmUsed;
    private LocalDateTime analyzedAt;

    public IncidentResponse() {}

    // Getters and Setters
    public String getIncidentId() { return incidentId; }
    public void setIncidentId(String incidentId) { this.incidentId = incidentId; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getLogAnalysis() { return logAnalysis; }
    public void setLogAnalysis(String logAnalysis) { this.logAnalysis = logAnalysis; }
    public String getMetricCorrelation() { return metricCorrelation; }
    public void setMetricCorrelation(String metricCorrelation) { this.metricCorrelation = metricCorrelation; }
    public String getRootCause() { return rootCause; }
    public void setRootCause(String rootCause) { this.rootCause = rootCause; }
    public String getRecommendedActions() { return recommendedActions; }
    public void setRecommendedActions(String recommendedActions) { this.recommendedActions = recommendedActions; }
    public String getLlmUsed() { return llmUsed; }
    public void setLlmUsed(String llmUsed) { this.llmUsed = llmUsed; }
    public LocalDateTime getAnalyzedAt() { return analyzedAt; }
    public void setAnalyzedAt(LocalDateTime analyzedAt) { this.analyzedAt = analyzedAt; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final IncidentResponse response = new IncidentResponse();
        public Builder incidentId(String v) { response.incidentId = v; return this; }
        public Builder severity(String v) { response.severity = v; return this; }
        public Builder logAnalysis(String v) { response.logAnalysis = v; return this; }
        public Builder metricCorrelation(String v) { response.metricCorrelation = v; return this; }
        public Builder rootCause(String v) { response.rootCause = v; return this; }
        public Builder recommendedActions(String v) { response.recommendedActions = v; return this; }
        public Builder llmUsed(String v) { response.llmUsed = v; return this; }
        public Builder analyzedAt(LocalDateTime v) { response.analyzedAt = v; return this; }
        public IncidentResponse build() { return response; }
    }
}