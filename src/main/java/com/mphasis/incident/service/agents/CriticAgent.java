package com.mphasis.incident.service.agents;

import com.mphasis.incident.model.IncidentState;
import com.mphasis.incident.service.LLMRouterService;
import org.springframework.stereotype.Component;
import java.util.logging.Logger;

@Component
public class CriticAgent implements AgentNode {

    private static final Logger log = Logger.getLogger(CriticAgent.class.getName());
    private final LLMRouterService llmRouter;

    public CriticAgent(LLMRouterService llmRouter) {
        this.llmRouter = llmRouter;
    }

    @Override
    public String getName() { return "critic_agent"; }

    @Override
    public IncidentState process(IncidentState state) {
        log.info("Node: critic_agent evaluating root cause");
        state.setCurrentNode(getName());
        state.addAgentLog("Critic Agent: Evaluating root cause analysis");

        String prompt = "You are a Critic Agent evaluating a Root Cause Analysis.\n\n" +
                "VERDICT rules — be strict:\n" +
                "- APPROVE: root cause is clearly supported by SPECIFIC log evidence\n" +
                "- REFINE: root cause is vague or missing contributing factors\n" +
                "- ESCALATE if ANY of these are true:\n" +
                "  * Error messages contain 'null', 'unknown', 'undefined', 'redacted'\n" +
                "  * Multiple unrelated services fail with no common dependency\n" +
                "  * Confidence in root cause analysis is LOW\n" +
                "  * No specific log line directly proves the root cause\n" +
                "  * Monitoring or metrics are unavailable\n\n" +
                "Respond EXACTLY:\n" +
                "VERDICT: <APPROVE/REFINE/ESCALATE>\n" +
                "CONFIDENCE_ASSESSMENT: <HIGH/MEDIUM/LOW>\n" +
                "FEEDBACK: <brief feedback>\n" +
                "MISSING_ANALYSIS: <what's missing>\n\n" +
                "Root Cause Analysis:\n" + state.getRootCause() + "\n\n" +
                "Original logs:\n" + formatLogs(state);

        String feedback = llmRouter.route(prompt, state.isSensitive());
        state.setCriticFeedback(feedback);

        // Parse verdict and set next node
        String upper = feedback.toUpperCase();

        if (upper.contains("VERDICT: APPROVE")) {
            log.info("Critic: APPROVED — proceeding to summary");
            state.setConfidence("HIGH");
            state.setRefinedRootCause(state.getRootCause());
            state.setNextNode("summary_writer");
            state.addAgentLog("Critic Agent: APPROVED — root cause is solid");

        } else if (upper.contains("VERDICT: REFINE") &&
                state.getRootCauseAttempts() < 2) {
            // Send back to root cause agent for refinement
            log.info("Critic: REFINE — sending back to root cause agent");
            state.setConfidence("MEDIUM");
            state.setNextNode("root_cause_analyzer");
            state.addAgentLog("Critic Agent: REFINE — requesting improved analysis");

        } else {
            // Max attempts reached OR escalate verdict
            log.info("Critic: ESCALATE — routing to human review");
            state.setConfidence("LOW");
            state.setRequiresHumanReview(true);
            state.setRefinedRootCause(state.getRootCause());
            state.setNextNode("summary_writer");
            state.addAgentLog("Critic Agent: ESCALATED — human review required");
        }

        return state;
    }

    private String formatLogs(IncidentState state) {
        return state.getLogs().stream()
                .map(l -> "[" + l.getTimestamp() + "] " +
                        l.getService() + " " + l.getLevel() + ": " + l.getMessage())
                .collect(java.util.stream.Collectors.joining("\n"));
    }
}