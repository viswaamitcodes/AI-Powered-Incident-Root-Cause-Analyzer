package com.mphasis.incident.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class IncidentResponse {
    private String incidentId;
    private String severity;
    private String logAnalysis;
    private String metricCorrelation;
    private String rootCause;
    private String recommendedActions;
    private String llmUsed;
    private LocalDateTime analyzedAt;
    private String confidence;
    private boolean requiresHumanReview;
    private int rootCauseAttempts;
    private List<String> agentLog;
    private String criticFeedback;
    private List<String> toolCallLog;
    private Map<String, String> systemMetrics;

    public IncidentResponse() {}

    public String getIncidentId() { return incidentId; }
    public void setIncidentId(String v) { this.incidentId = v; }
    public String getSeverity() { return severity; }
    public void setSeverity(String v) { this.severity = v; }
    public String getLogAnalysis() { return logAnalysis; }
    public void setLogAnalysis(String v) { this.logAnalysis = v; }
    public String getMetricCorrelation() { return metricCorrelation; }
    public void setMetricCorrelation(String v) { this.metricCorrelation = v; }
    public String getRootCause() { return rootCause; }
    public void setRootCause(String v) { this.rootCause = v; }
    public String getRecommendedActions() { return recommendedActions; }
    public void setRecommendedActions(String v) { this.recommendedActions = v; }
    public String getLlmUsed() { return llmUsed; }
    public void setLlmUsed(String v) { this.llmUsed = v; }
    public LocalDateTime getAnalyzedAt() { return analyzedAt; }
    public void setAnalyzedAt(LocalDateTime v) { this.analyzedAt = v; }
    public String getConfidence() { return confidence; }
    public void setConfidence(String v) { this.confidence = v; }
    public boolean isRequiresHumanReview() { return requiresHumanReview; }
    public void setRequiresHumanReview(boolean v) { this.requiresHumanReview = v; }
    public int getRootCauseAttempts() { return rootCauseAttempts; }
    public void setRootCauseAttempts(int v) { this.rootCauseAttempts = v; }
    public List<String> getAgentLog() { return agentLog; }
    public void setAgentLog(List<String> v) { this.agentLog = v; }
    public String getCriticFeedback() { return criticFeedback; }
    public void setCriticFeedback(String v) { this.criticFeedback = v; }
    public List<String> getToolCallLog() { return toolCallLog; }
    public void setToolCallLog(List<String> v) { this.toolCallLog = v; }
    public Map<String, String> getSystemMetrics() { return systemMetrics; }
    public void setSystemMetrics(Map<String, String> v) { this.systemMetrics = v; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final IncidentResponse r = new IncidentResponse();
        public Builder incidentId(String v) { r.incidentId = v; return this; }
        public Builder severity(String v) { r.severity = v; return this; }
        public Builder logAnalysis(String v) { r.logAnalysis = v; return this; }
        public Builder metricCorrelation(String v) { r.metricCorrelation = v; return this; }
        public Builder rootCause(String v) { r.rootCause = v; return this; }
        public Builder recommendedActions(String v) { r.recommendedActions = v; return this; }
        public Builder llmUsed(String v) { r.llmUsed = v; return this; }
        public Builder analyzedAt(LocalDateTime v) { r.analyzedAt = v; return this; }
        public Builder confidence(String v) { r.confidence = v; return this; }
        public Builder requiresHumanReview(boolean v) { r.requiresHumanReview = v; return this; }
        public Builder rootCauseAttempts(int v) { r.rootCauseAttempts = v; return this; }
        public Builder agentLog(List<String> v) { r.agentLog = v; return this; }
        public Builder criticFeedback(String v) { r.criticFeedback = v; return this; }
        public Builder toolCallLog(List<String> v) { r.toolCallLog = v; return this; }
        public Builder systemMetrics(Map<String, String> v) { r.systemMetrics = v; return this; }
        public IncidentResponse build() { return r; }
    }
}