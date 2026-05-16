package com.mphasis.incident.service.agents;

import com.mphasis.incident.model.IncidentState;
import com.mphasis.incident.service.LLMRouterService;
import org.springframework.stereotype.Component;
import java.util.logging.Logger;

@Component
public class SummaryWriterNode implements AgentNode {

    private static final Logger log = Logger.getLogger(SummaryWriterNode.class.getName());
    private final LLMRouterService llmRouter;

    public SummaryWriterNode(LLMRouterService llmRouter) {
        this.llmRouter = llmRouter;
    }

    @Override
    public String getName() { return "summary_writer"; }

    @Override
    public IncidentState process(IncidentState state) {
        log.info("Node: summary_writer running");
        state.setCurrentNode(getName());
        state.addAgentLog("Agent 4 (Summary Writer): Started");

        String humanReviewNote = state.isRequiresHumanReview() ?
                "\n⚠️ NOTE: This analysis has LOW confidence and requires human review.\n" : "";

        String prompt = "You are Summary Writer Agent (4/4) in a multi-agent system.\n\n" +
                "Create a professional incident report.\n" +
                "Severity: " + state.getSeverity() + "\n" +
                "Confidence: " + state.getConfidence() + "\n" +
                humanReviewNote +
                "\nRoot Cause Analysis:\n" + state.getRefinedRootCause() + "\n\n" +
                "Critic Validation:\n" + state.getCriticFeedback() + "\n\n" +
                "Generate:\n" +
                "## Executive Summary\n" +
                "## Technical Root Cause\n" +
                "## Immediate Actions Required\n" +
                "## Prevention Recommendations\n" +
                "## Estimated Resolution Time\n" +
                (state.isRequiresHumanReview() ?
                        "## ⚠️ Human Review Required\n(Explain why human review is needed)" : "");

        String report = llmRouter.route(prompt, state.isSensitive());
        state.setFinalReport(report);
        state.setNextNode("END");
        state.addAgentLog("Agent 4 (Summary Writer): Completed");

        return state;
    }
}