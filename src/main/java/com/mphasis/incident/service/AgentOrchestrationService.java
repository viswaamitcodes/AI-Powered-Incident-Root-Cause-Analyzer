package com.mphasis.incident.service;

import com.mphasis.incident.model.IncidentRequest;
import com.mphasis.incident.model.IncidentResponse;
import com.mphasis.incident.model.IncidentState;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class AgentOrchestrationService {

    private static final Logger log =
            Logger.getLogger(AgentOrchestrationService.class.getName());

    private final AgentGraph agentGraph;
    private final LLMRouterService llmRouter;
    private final IncidentToolService toolService;

    public AgentOrchestrationService(AgentGraph agentGraph,
                                     LLMRouterService llmRouter,
                                     IncidentToolService toolService) {
        this.agentGraph = agentGraph;
        this.llmRouter = llmRouter;
        this.toolService = toolService;
    }

    public IncidentResponse analyze(IncidentRequest request) {
        log.info("Starting graph-based analysis for: " + request.getIncidentId());

        toolService.setCurrentLogs(request.getLogs());

        IncidentState initialState = new IncidentState();
        initialState.setIncidentId(request.getIncidentId());
        initialState.setLogs(request.getLogs());
        initialState.setSensitive(request.isSensitive());

        IncidentState finalState = agentGraph.run(initialState);

        // Compute system metrics from tool service
        Map<String, String> metrics = toolService.computeSystemMetrics();

        // Update tool calls count in metrics
        Map<String, String> allMetrics = new java.util.HashMap<>(metrics);
        allMetrics.put("toolCallsMade",
                String.valueOf(toolService.getToolCallLog().size()));

        IncidentResponse response = new IncidentResponse();
        response.setIncidentId(finalState.getIncidentId());
        response.setSeverity(finalState.getSeverity());
        response.setLogAnalysis(finalState.getLogAnalysis());
        response.setMetricCorrelation(finalState.getMetricCorrelation());
        response.setRootCause(finalState.getRefinedRootCause() != null ?
                finalState.getRefinedRootCause() : finalState.getRootCause());
        response.setRecommendedActions(finalState.getFinalReport());
        response.setLlmUsed(llmRouter.getLLMName(request.isSensitive()));
        response.setAnalyzedAt(LocalDateTime.now());
        response.setConfidence(finalState.getConfidence());
        response.setRequiresHumanReview(finalState.isRequiresHumanReview());
        response.setRootCauseAttempts(finalState.getRootCauseAttempts());
        response.setAgentLog(finalState.getAgentLog());
        response.setCriticFeedback(finalState.getCriticFeedback());
        response.setToolCallLog(toolService.getToolCallLog());
        response.setSystemMetrics(allMetrics);

        return response;
    }
}