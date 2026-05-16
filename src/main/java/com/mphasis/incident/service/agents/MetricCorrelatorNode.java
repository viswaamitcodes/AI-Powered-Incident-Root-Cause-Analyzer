package com.mphasis.incident.service.agents;

import com.mphasis.incident.model.IncidentState;
import com.mphasis.incident.service.LLMRouterService;
import org.springframework.stereotype.Component;
import java.util.logging.Logger;

@Component
public class MetricCorrelatorNode implements AgentNode {

    private static final Logger log = Logger.getLogger(MetricCorrelatorNode.class.getName());
    private final LLMRouterService llmRouter;

    public MetricCorrelatorNode(LLMRouterService llmRouter) {
        this.llmRouter = llmRouter;
    }

    @Override
    public String getName() { return "metric_correlator"; }

    @Override
    public IncidentState process(IncidentState state) {
        log.info("Node: metric_correlator running");
        state.setCurrentNode(getName());
        state.addAgentLog("Agent 2 (Metric Correlator): Started");

        String prompt = "You are Metric Correlator Agent (2/4) in a multi-agent system.\n\n" +
                "Based on this log analysis, identify:\n" +
                "1. Metrics that likely spiked (CPU, memory, DB connections, response time, error rate)\n" +
                "2. Cascade failure patterns between services\n" +
                "3. Bottlenecks and saturation points\n\n" +
                "Respond in this exact format:\n" +
                "SEVERITY: <HIGH/MEDIUM/LOW>\n" +
                "METRICS_AFFECTED: <comma separated list>\n" +
                "CASCADE_PATTERN: <description>\n" +
                "BOTTLENECK: <primary bottleneck>\n\n" +
                "Log Analysis from Agent 1:\n" + state.getLogAnalysis();

        String correlation = llmRouter.route(prompt, state.isSensitive());
        state.setMetricCorrelation(correlation);

        // Extract severity
        String upper = correlation.toUpperCase();
        if (upper.contains("SEVERITY: HIGH")) state.setSeverity("HIGH");
        else if (upper.contains("SEVERITY: MEDIUM")) state.setSeverity("MEDIUM");
        else state.setSeverity("LOW");

        state.setNextNode("root_cause_analyzer");
        state.addAgentLog("Agent 2 (Metric Correlator): Completed — Severity: " + state.getSeverity());

        return state;
    }
}