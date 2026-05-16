package com.mphasis.incident.service.agents;

import com.mphasis.incident.model.IncidentState;
import com.mphasis.incident.model.LogEntry;
import com.mphasis.incident.service.IngestionService;
import com.mphasis.incident.service.LLMRouterService;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Component
public class LogAnalyzerNode implements AgentNode {

    private static final Logger log = Logger.getLogger(LogAnalyzerNode.class.getName());
    private final LLMRouterService llmRouter;
    private final IngestionService ingestionService;

    public LogAnalyzerNode(LLMRouterService llmRouter,
                           IngestionService ingestionService) {
        this.llmRouter = llmRouter;
        this.ingestionService = ingestionService;
    }

    @Override
    public String getName() { return "log_analyzer"; }

    @Override
    public IncidentState process(IncidentState state) {
        log.info("Node: log_analyzer running");
        state.setCurrentNode(getName());
        state.addAgentLog("Agent 1 (Log Analyzer): Started");

        // RAG context
        String logsText = formatLogs(state.getLogs());
        List<Document> similar = ingestionService.searchSimilar(
                logsText.substring(0, Math.min(300, logsText.length())));
        String ragContext = similar.stream()
                .map(Document::getText)
                .limit(3)
                .collect(Collectors.joining("\n---\n"));

        String prompt = "You are Log Analyzer Agent (1/4).\n\n" +
                "You have tools available. Use them in this order:\n" +
                "1. Call getFailureTimeline() to see event sequence\n" +
                "2. Call getErrorFrequency() to find most affected service\n" +
                "3. Call getErrorLogs() to examine critical failures\n" +
                "4. Call searchHistoricalIncidents() with the primary error message\n\n" +
                "After using tools, provide:\n" +
                "1. Error patterns and frequency (from tool results)\n" +
                "2. Affected services (from tool results)\n" +
                "3. Timeline of events (from tool results)\n" +
                "4. Similar historical incidents found\n\n" +
                "Current incident logs for context:\n" + logsText;

        String analysis = llmRouter.route(prompt, state.isSensitive());
        state.setLogAnalysis(analysis);
        state.setNextNode("metric_correlator");
        state.addAgentLog("Agent 1 (Log Analyzer): Completed");

        return state;
    }

    private String formatLogs(List<LogEntry> logs) {
        return logs.stream()
                .map(l -> "[" + l.getTimestamp() + "] " +
                        l.getService() + " " + l.getLevel() + ": " + l.getMessage())
                .collect(Collectors.joining("\n"));
    }
}