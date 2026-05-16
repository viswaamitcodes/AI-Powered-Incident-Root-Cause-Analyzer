package com.mphasis.incident.service.agents;

import com.mphasis.incident.model.IncidentState;
import com.mphasis.incident.service.LLMRouterService;
import org.springframework.stereotype.Component;
import java.util.logging.Logger;

@Component
public class RootCauseNode implements AgentNode {

    private static final Logger log = Logger.getLogger(RootCauseNode.class.getName());
    private final LLMRouterService llmRouter;

    public RootCauseNode(LLMRouterService llmRouter) {
        this.llmRouter = llmRouter;
    }

    @Override
    public String getName() { return "root_cause_analyzer"; }

    @Override
    public IncidentState process(IncidentState state) {

        log.info("Node: root_cause_analyzer running (attempt " + (state.getRootCauseAttempts() + 1) + ")");
        state.setCurrentNode(getName());
        state.incrementRootCauseAttempts();
        state.addAgentLog("Agent 3 (Root Cause): Attempt " + state.getRootCauseAttempts());

        // If this is a retry — include critic feedback
        String criticContext = "";
        if (state.getCriticFeedback() != null && !state.getCriticFeedback().isEmpty()) {
            criticContext = "\n\nPREVIOUS ATTEMPT WAS REJECTED BY CRITIC AGENT.\n" +
                    "Critic feedback:\n" + state.getCriticFeedback() +
                    "\n\nPlease refine your analysis addressing the above concerns.\n";
        }

        String prompt = "You are Root Cause Analyzer Agent (3/4).\n\n" +
                criticContext +
                "Use tools to gather evidence:\n" +
                "1. Call lookupKnownIssues() with the primary error message\n" +
                "2. Call getLogsForService() for the most affected service\n" +
                "3. Call getWarnLogs() to find early warning signals\n\n" +
                "Respond EXACTLY in this format:\n" +
                "ROOT_CAUSE: <single primary cause based on tool evidence>\n" +
                "CONTRIBUTING_FACTORS: <numbered list>\n" +
                "IMPACT: <business impact>\n" +
                "CONFIDENCE: <HIGH/MEDIUM/LOW>\n" +
                "EVIDENCE: <specific tool results supporting this>\n\n" +
                "Log Analysis from Agent 1:\n" + state.getLogAnalysis() + "\n\n" +
                "Metric Correlation from Agent 2:\n" + state.getMetricCorrelation();

        String rootCause = llmRouter.route(prompt, state.isSensitive());
        state.setRootCause(rootCause);
        state.setNextNode("critic_agent");
        state.addAgentLog("Agent 3 (Root Cause): Completed");

        return state;
    }
}