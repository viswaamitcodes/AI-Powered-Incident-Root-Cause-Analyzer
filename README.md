# 🔍 AI-Powered Incident Root Cause Analyzer

> **Mphasis Hiring Hackathon — May 16, 2026**  
> Built by **Viswaamit** | Role: Developer (Java GenAI)

An intelligent platform that automatically analyzes production incident logs using a **4-agent AI pipeline** with a self-critiquing feedback loop, RAG-powered context retrieval, and security-aware dual LLM routing.

---

## 🏗️ Architecture

```
Raw Logs (any format)
        ↓
Log Parser (auto-detects format)
        ↓
Spring Boot REST API (port 8080)
        ↓
AgentOrchestrationService
        ↓
┌─────────────────────────────────────────────────┐
│         LangGraph-style Agent Graph (Java)       │
│                                                  │
│  START                                           │
│    ↓                                             │
│  LogAnalyzerNode (Agent 1)                       │
│    ↓  calls: getFailureTimeline()                │
│    ↓  calls: getErrorFrequency()                 │
│    ↓  calls: getErrorLogs()                      │
│    ↓  calls: searchHistoricalIncidents() [RAG]   │
│                                                  │
│  MetricCorrelatorNode (Agent 2)                  │
│    ↓  determines: SEVERITY HIGH/MEDIUM/LOW       │
│                                                  │
│  RootCauseNode (Agent 3)                         │
│    ↓  calls: lookupKnownIssues()                 │
│    ↓  calls: getLogsForService()                 │
│    ↓  calls: getWarnLogs()                       │
│                                                  │
│  CriticAgent ← THE STAR                          │
│    ↓                                             │
│  [Conditional Edges]                             │
│    ├── APPROVE  → SummaryWriterNode              │
│    ├── REFINE   → RootCauseNode (feedback loop!) │
│    └── ESCALATE → Human Review flag              │
│                                                  │
│  SummaryWriterNode (Agent 4)                     │
│    ↓                                             │
│  END                                             │
└─────────────────────────────────────────────────┘
        ↓
LLMRouterService
    ├── sensitive=false → Groq Cloud (fast)
    └── sensitive=true  → Ollama Local (secure)
        ↓
IncidentResponse + systemMetrics + toolCallLog
        ↓
Live UI Dashboard (real-time agent visualization)
```

---

## ✨ Key Features

- **4-Agent Pipeline** — Specialized agents for log analysis, metric correlation, root cause identification, and report generation
- **Self-Critiquing Feedback Loop** — Critic Agent evaluates root cause and can send Agent 3 back for refinement (up to 2 retries)
- **7 Tool Functions** — Agents call programmatic tools to gather evidence before forming conclusions
- **RAG-Powered Context** — Every analysis grounded in historical incident data stored in pgvector
- **Dual LLM Router** — Security-first: sensitive data → local Ollama, general queries → Groq cloud
- **Human-in-the-Loop** — Low confidence incidents escalate to human review automatically ✅ BONUS
- **Real-time Streaming** — Token streaming via WebFlux ✅ BONUS
- **Spring AI Native** — Full Spring Boot integration ✅ BONUS
- **Live UI Dashboard** — Animated agent graph with real-time metrics and tool call tracking

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.4.1 |
| AI Orchestration | Spring AI 1.0.0-RC1 |
| Agent Graph | Java-native LangGraph implementation |
| Cloud LLM | Groq (llama-3.3-70b-versatile) |
| Local LLM | Ollama (llama3.2:1b) |
| Embeddings | Ollama (nomic-embed-text, 768-dim) |
| Vector Store | pgvector (PostgreSQL extension) |
| Streaming | Spring WebFlux (Flux) |
| Database | PostgreSQL 15 (Docker) |
| API Docs | SpringDoc OpenAPI (Swagger UI) |

---

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Maven 3.9+
- Docker Desktop
- Ollama ([download here](https://ollama.com/download))

### 1. Start pgvector
```bash
docker run --name pgvector \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=incidentdb \
  -p 5433:5432 \
  -d ankane/pgvector
```

### 2. Pull Ollama models
```bash
ollama pull llama3.2:1b
ollama pull nomic-embed-text
```

### 3. Configure API key
Edit `src/main/resources/application.properties`:
```properties
spring.ai.openai.api-key=YOUR_GROQ_API_KEY
spring.ai.openai.base-url=https://api.groq.com/openai
spring.ai.openai.chat.options.model=llama-3.3-70b-versatile
```
Get a free Groq API key at [console.groq.com](https://console.groq.com)

### 4. Run
```bash
mvn spring-boot:run
```

### 5. Open UI
```
http://localhost:8080/index.html
```

### 6. Swagger UI
```
http://localhost:8080/swagger-ui.html
```

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/incidents/ingest` | Ingest logs into pgvector RAG store |
| POST | `/api/incidents/analyze` | Full 4-agent graph analysis |
| POST | `/api/incidents/analyze/stream` | Real-time streaming analysis |
| GET | `/api/incidents/health` | Health check |
| GET | `/api/incidents/sample-logs` | Sample logs for testing |

---

## 🤖 Agent Pipeline

### Agent 1 — Log Analyzer
Calls 4 tools before LLM analysis: `getFailureTimeline()`, `getErrorFrequency()`, `getErrorLogs()`, `searchHistoricalIncidents()` (RAG)

### Agent 2 — Metric Correlator
Receives Agent 1 output, infers metric spikes, identifies cascade patterns, determines severity: **HIGH / MEDIUM / LOW**

### Agent 3 — Root Cause Analyzer
Calls 3 tools: `lookupKnownIssues()`, `getLogsForService()`, `getWarnLogs()`. Can run multiple times if Critic requests refinement.

### Critic Agent ← The Star
Evaluates root cause with verdict:
- **APPROVE** → analysis is solid, proceed to summary
- **REFINE** → send back to Agent 3 with specific feedback (feedback loop!)
- **ESCALATE** → ambiguous incident, flag for human review

### Agent 4 — Summary Writer
Generates professional incident report: Executive Summary, Technical Root Cause, Immediate Actions, Prevention Recommendations, Estimated Resolution Time.

---

## 🔧 Tool Functions

| Tool | Description |
|---|---|
| `getFailureTimeline()` | Chronological timeline of ERROR and WARN events |
| `getErrorFrequency()` | Error count per service sorted by frequency |
| `getErrorLogs()` | All ERROR level logs from current incident |
| `getWarnLogs()` | All WARN level logs (early warning signals) |
| `getLogsForService(name)` | All logs for a specific service |
| `lookupKnownIssues(error)` | Knowledge base lookup for common patterns |
| `searchHistoricalIncidents(pattern)` | RAG similarity search in pgvector |

---

## 🔒 Security Architecture

```
sensitive: false → Groq Cloud API (fast, general queries)
sensitive: true  → Local Ollama (data never leaves machine)
                   + automatic fallback to Groq if Ollama unavailable
```

---

## 🧠 LangGraph Concepts — Java Native

| LangGraph (Python) | Our Java Implementation |
|---|---|
| `TypedDict` state | `IncidentState.java` |
| `add_node()` | `nodes.put()` in `AgentGraph.java` |
| `add_edge()` | `state.setNextNode()` in each agent |
| `add_conditional_edges()` | `applyConditionalEdges()` |
| `workflow.compile()` | `AgentGraph` constructor |
| `app.invoke()` | `agentGraph.run()` |
| `interrupt_before` | `requiresHumanReview` flag |
| `END` constant | `"END"` string check |

---

## 📊 Demo Scenarios

| Scenario | Expected Result |
|---|---|
| 💾 DB Cascade | HIGH severity, APPROVE, clear root cause |
| 🧠 Memory Leak | HIGH severity, APPROVE, OOM identified |
| 📨 Kafka Failure | HIGH severity, APPROVE or REFINE |
| 🔐 Security Breach | HIGH severity, APPROVE, attack detected |
| ⚠️ Ambiguous | LOW confidence, ESCALATE, human review |

---

## 🎯 Evaluation Criteria Coverage

| Criteria | Implementation | Status |
|---|---|---|
| Ingest & Correlate | pgvector RAG + log ingestion | ✅ |
| Agentic Root Cause Analysis | 4-agent graph with feedback loop | ✅ |
| RAG-Powered Context | pgvector similarity search | ✅ |
| Incident Summarization | Agent 4 structured reports | ✅ |
| Tool-Use & Function Calling | 7 programmatic tools | ✅ |
| Scalable Backend | Spring Boot + WebFlux | ✅ |
| Spring AI Integration | Native Spring AI RC1 | ✅ **BONUS** |
| Human-in-the-Loop | Critic escalation path | ✅ **BONUS** |
| Streaming Responses | WebFlux Flux streaming | ✅ **BONUS** |

---

## 📁 Project Structure

```
src/main/java/com/mphasis/incident/
├── IncidentAnalyzerApp.java
├── config/LLMConfig.java
├── controller/IncidentController.java
├── model/
│   ├── LogEntry.java
│   ├── IncidentRequest.java
│   ├── IncidentResponse.java
│   └── IncidentState.java
├── service/
│   ├── AgentGraph.java
│   ├── AgentOrchestrationService.java
│   ├── IngestionService.java
│   ├── IncidentToolService.java
│   ├── LLMRouterService.java
│   └── agents/
│       ├── AgentNode.java
│       ├── LogAnalyzerNode.java
│       ├── MetricCorrelatorNode.java
│       ├── RootCauseNode.java
│       ├── CriticAgent.java
│       └── SummaryWriterNode.java
src/main/resources/
├── application.properties
└── static/index.html
```

---

## 👨‍💻 Developer

**Viswaamit** | Mphasis Hiring Hackathon — May 16, 2026  
Built with Java 21, Spring AI RC1, pgvector, Groq, and Ollama.
