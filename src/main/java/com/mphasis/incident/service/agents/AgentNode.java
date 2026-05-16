package com.mphasis.incident.service.agents;

import com.mphasis.incident.model.IncidentState;

public interface AgentNode {
    String getName();
    IncidentState process(IncidentState state);
}