package com.mphasis.incident.service;

import com.mphasis.incident.model.IncidentState;
import com.mphasis.incident.service.agents.*;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class AgentGraph {

    private static final Logger log = Logger.getLogger(AgentGraph.class.getName());

    // Node registry — like LangGraph's add_node()
    private final Map<String, AgentNode> nodes = new HashMap<>();

    public AgentGraph(
            LogAnalyzerNode logAnalyzer,
            MetricCorrelatorNode metricCorrelator,
            RootCauseNode rootCause,
            CriticAgent critic,
            SummaryWriterNode summaryWriter) {

        // Register all nodes
        nodes.put(logAnalyzer.getName(), logAnalyzer);
        nodes.put(metricCorrelator.getName(), metricCorrelator);
        nodes.put(rootCause.getName(), rootCause);
        nodes.put(critic.getName(), critic);
        nodes.put(summaryWriter.getName(), summaryWriter);

        log.info("AgentGraph initialized with nodes: " + nodes.keySet());
    }

    public IncidentState run(IncidentState initialState) {
        IncidentState state = initialState;

        // Entry point — like LangGraph's set_entry_point()
        state.setNextNode("log_analyzer");

        log.info("AgentGraph: Starting execution for incident: " +
                state.getIncidentId());

        int maxSteps = 10; // safety limit — prevent infinite loops
        int steps = 0;

        // Graph execution loop — like LangGraph's compiled graph
        while (!"END".equals(state.getNextNode()) && steps < maxSteps) {
            String nextNode = state.getNextNode();
            steps++;

            log.info("AgentGraph: Step " + steps + " — executing node: " + nextNode);

            AgentNode node = nodes.get(nextNode);
            if (node == null) {
                log.warning("AgentGraph: Unknown node: " + nextNode + " — stopping");
                break;
            }

            // Execute the node — updates state and sets nextNode
            state = node.process(state);

            log.info("AgentGraph: Node " + nextNode +
                    " completed — next: " + state.getNextNode());

            // Conditional edge logic — like LangGraph's add_conditional_edges()
            state = applyConditionalEdges(state, nextNode);
        }

        if (steps >= maxSteps) {
            log.warning("AgentGraph: Max steps reached — forcing end");
            state.addAgentLog("SAFETY: Max steps reached, forcing termination");
        }

        log.info("AgentGraph: Execution complete in " + steps + " steps");
        return state;
    }

    // Conditional edges — like LangGraph's add_conditional_edges()
    private IncidentState applyConditionalEdges(IncidentState state,
                                                String completedNode) {
        if ("critic_agent".equals(completedNode)) {
            String next = state.getNextNode();

            // Edge: critic → root_cause (REFINE)
            if ("root_cause_analyzer".equals(next)) {
                log.info("Conditional edge: critic → root_cause (REFINE feedback loop)");
                state.addAgentLog("GRAPH: Feedback loop activated — refining root cause");
            }

            // Edge: critic → summary_writer (APPROVE or ESCALATE)
            else if ("summary_writer".equals(next)) {
                if (state.isRequiresHumanReview()) {
                    log.info("Conditional edge: critic → summary_writer (ESCALATE)");
                    state.addAgentLog("GRAPH: Escalation path — human review flagged");
                } else {
                    log.info("Conditional edge: critic → summary_writer (APPROVE)");
                    state.addAgentLog("GRAPH: Approval path — high confidence");
                }
            }
        }
        return state;
    }
}