package com.mphasis.incident.service;

import com.mphasis.incident.model.IncidentRequest;
import com.mphasis.incident.model.IncidentResponse;
import com.mphasis.incident.model.LogEntry;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class AgentOrchestrationService {

    private static final Logger log = Logger.getLogger(AgentOrchestrationService.class.getName());

    private final LLMRouterService llmRouter;
    private final IngestionService ingestionService;

    public AgentOrchestrationService(LLMRouterService llmRouter,
                                     IngestionService ingestionService) {
        this.llmRouter = llmRouter;
        this.ingestionService = ingestionService;
    }

    public IncidentResponse analyze(IncidentRequest request) {
        log.info("Starting 4-agent analysis for: " + request.getIncidentId());
        String logsText = formatLogs(request.getLogs());
        boolean sensitive = request.isSensitive();

        // RAG — retrieve similar incidents
        List<Document> similar = ingestionService.searchSimilar(
                logsText.substring(0, Math.min(300, logsText.length())));
        String ragContext = similar.stream()
                .map(Document::getContent)
                .limit(3)
                .collect(Collectors.joining("\n---\n"));

        // Agent 1 — Log Analyzer
        log.info("Agent 1: Log Analyzer running...");
        String logAnalysis = llmRouter.route(
                buildLogAnalyzerPrompt(logsText, ragContext), sensitive);

        // Agent 2 — Metric Correlator
        log.info("Agent 2: Metric Correlator running...");
        String metricCorrelation = llmRouter.route(
                buildMetricPrompt(logAnalysis), sensitive);

        // Agent 3 — Root Cause Analyzer
        log.info("Agent 3: Root Cause Analyzer running...");
        String rootCause = llmRouter.route(
                buildRootCausePrompt(logAnalysis, metricCorrelation), sensitive);

        // Human Checkpoint
        String severity = determineSeverity(rootCause);
        log.info("Human Checkpoint: Severity = " + severity);

        // Agent 4 — Summary Writer
        log.info("Agent 4: Summary Writer running...");
        String summary = llmRouter.route(
                buildSummaryPrompt(rootCause, severity), sensitive);

        IncidentResponse response = IncidentResponse.builder()
                .incidentId(request.getIncidentId())
                .severity(severity)
                .logAnalysis(logAnalysis)
                .metricCorrelation(metricCorrelation)
                .rootCause(rootCause)
                .recommendedActions(summary)
                .llmUsed(llmRouter.getLLMName(sensitive))
                .analyzedAt(LocalDateTime.now())
                .build();

        return response;
    }

    private String buildLogAnalyzerPrompt(String logs, String context) {
        return "You are Log Analyzer Agent (1/4).\n" +
                "Analyze these logs and identify:\n" +
                "1. Error patterns and frequency\n" +
                "2. Affected services\n" +
                "3. Timeline of events\n" +
                "4. Anomalies\n\n" +
                "Historical context from RAG:\n" +
                (context.isEmpty() ? "None found" : context) + "\n\n" +
                "Current logs:\n" + logs;
    }

    private String buildMetricPrompt(String logAnalysis) {
        return "You are Metric Correlator Agent (2/4).\n" +
                "Based on log analysis identify:\n" +
                "1. Metrics that likely spiked\n" +
                "2. Cascade failure patterns\n" +
                "3. Severity: HIGH / MEDIUM / LOW\n\n" +
                "Log Analysis:\n" + logAnalysis + "\n\n" +
                "Format:\nSEVERITY: <HIGH/MEDIUM/LOW>\n" +
                "METRICS_AFFECTED: <list>\nCASCADE_PATTERN: <description>";
    }

    private String buildRootCausePrompt(String logAnalysis, String metrics) {
        return "You are Root Cause Analyzer Agent (3/4).\n" +
                "Determine:\n" +
                "1. PRIMARY root cause\n" +
                "2. Contributing factors\n" +
                "3. Business impact\n" +
                "4. Confidence: HIGH/MEDIUM/LOW\n\n" +
                "Log Analysis: " + logAnalysis + "\n" +
                "Metric Correlation: " + metrics + "\n\n" +
                "Format:\nROOT_CAUSE: <cause>\n" +
                "CONTRIBUTING_FACTORS: <list>\n" +
                "IMPACT: <impact>\nCONFIDENCE: <level>";
    }

    private String buildSummaryPrompt(String rootCause, String severity) {
        return "You are Summary Writer Agent (4/4).\n" +
                "Create incident report. Severity: " + severity + "\n\n" +
                "Root Cause:\n" + rootCause + "\n\n" +
                "Generate:\n" +
                "## Executive Summary\n" +
                "## Technical Root Cause\n" +
                "## Immediate Actions Required\n" +
                "## Prevention Recommendations\n" +
                "## Estimated Resolution Time";
    }

    private String determineSeverity(String text) {
        String upper = text.toUpperCase();
        if (upper.contains("HIGH") || upper.contains("CRITICAL") ||
                upper.contains("OUTAGE")) return "HIGH";
        if (upper.contains("MEDIUM") || upper.contains("DEGRADED")) return "MEDIUM";
        return "LOW";
    }

    private String formatLogs(List<LogEntry> logs) {
        return logs.stream()
                .map(l -> "[" + l.getTimestamp() + "] " +
                        l.getService() + " " + l.getLevel() + ": " + l.getMessage())
                .collect(Collectors.joining("\n"));
    }
}