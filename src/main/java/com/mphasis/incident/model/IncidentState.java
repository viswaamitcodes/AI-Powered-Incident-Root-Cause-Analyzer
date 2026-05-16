package com.mphasis.incident.model;

import java.util.ArrayList;
import java.util.List;

public class IncidentState {

    // Input
    private String incidentId;
    private List<LogEntry> logs;
    private boolean sensitive;

    // Agent outputs — built up as graph runs
    private String logAnalysis;
    private String metricCorrelation;
    private String rootCause;
    private String criticFeedback;
    private String refinedRootCause;
    private String finalReport;

    // Graph control
    private String severity;
    private String confidence;        // HIGH / MEDIUM / LOW
    private int rootCauseAttempts;    // prevent infinite loop
    private String currentNode;       // which agent is running
    private String nextNode;          // where to go next
    private boolean requiresHumanReview;
    private List<String> agentLog;    // audit trail

    public IncidentState() {
        this.agentLog = new ArrayList<>();
        this.rootCauseAttempts = 0;
        this.requiresHumanReview = false;
    }

    public void addAgentLog(String entry) {
        agentLog.add(entry);
    }

    // Getters and Setters
    public String getIncidentId() { return incidentId; }
    public void setIncidentId(String v) { this.incidentId = v; }
    public List<LogEntry> getLogs() { return logs; }
    public void setLogs(List<LogEntry> v) { this.logs = v; }
    public boolean isSensitive() { return sensitive; }
    public void setSensitive(boolean v) { this.sensitive = v; }
    public String getLogAnalysis() { return logAnalysis; }
    public void setLogAnalysis(String v) { this.logAnalysis = v; }
    public String getMetricCorrelation() { return metricCorrelation; }
    public void setMetricCorrelation(String v) { this.metricCorrelation = v; }
    public String getRootCause() { return rootCause; }
    public void setRootCause(String v) { this.rootCause = v; }
    public String getCriticFeedback() { return criticFeedback; }
    public void setCriticFeedback(String v) { this.criticFeedback = v; }
    public String getRefinedRootCause() { return refinedRootCause; }
    public void setRefinedRootCause(String v) { this.refinedRootCause = v; }
    public String getFinalReport() { return finalReport; }
    public void setFinalReport(String v) { this.finalReport = v; }
    public String getSeverity() { return severity; }
    public void setSeverity(String v) { this.severity = v; }
    public String getConfidence() { return confidence; }
    public void setConfidence(String v) { this.confidence = v; }
    public int getRootCauseAttempts() { return rootCauseAttempts; }
    public void incrementRootCauseAttempts() { this.rootCauseAttempts++; }
    public String getCurrentNode() { return currentNode; }
    public void setCurrentNode(String v) { this.currentNode = v; }
    public String getNextNode() { return nextNode; }
    public void setNextNode(String v) { this.nextNode = v; }
    public boolean isRequiresHumanReview() { return requiresHumanReview; }
    public void setRequiresHumanReview(boolean v) { this.requiresHumanReview = v; }
    public List<String> getAgentLog() { return agentLog; }
}