package com.mphasis.incident.controller;

import com.mphasis.incident.model.IncidentRequest;
import com.mphasis.incident.model.IncidentResponse;
import com.mphasis.incident.model.LogEntry;
import com.mphasis.incident.service.AgentOrchestrationService;
import com.mphasis.incident.service.IngestionService;
import com.mphasis.incident.service.LLMRouterService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private static final Logger log = Logger.getLogger(IncidentController.class.getName());

    private final AgentOrchestrationService orchestrationService;
    private final IngestionService ingestionService;
    private final LLMRouterService llmRouter;

    public IncidentController(
            AgentOrchestrationService orchestrationService,
            IngestionService ingestionService,
            LLMRouterService llmRouter) {
        this.orchestrationService = orchestrationService;
        this.ingestionService = ingestionService;
        this.llmRouter = llmRouter;
    }

    @PostMapping("/ingest")
    public ResponseEntity<Map<String, Object>> ingest(
            @RequestBody List<LogEntry> logs) {
        int count = ingestionService.ingestLogs(logs);
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "chunksIngested", count,
                "vectorStore", "pgvector"
        ));
    }

    @PostMapping("/analyze")
    public ResponseEntity<IncidentResponse> analyze(
            @RequestBody IncidentRequest request) {
        log.info("Analyzing incident: " + request.getIncidentId());
        return ResponseEntity.ok(orchestrationService.analyze(request));
    }

    @PostMapping(value = "/analyze/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> analyzeStream(@RequestBody IncidentRequest request) {
        String prompt = "Analyze this incident and provide root cause:\n" +
                request.getLogs().stream()
                        .map(l -> l.getService() + " " + l.getLevel() + ": " + l.getMessage())
                        .collect(Collectors.joining("\n"));
        return llmRouter.routeStream(prompt, request.isSensitive());
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "healthy",
                "service", "incident-analyzer",
                "agents", "4 agents active",
                "vectorStore", "pgvector",
                "llmRouter", "Groq + Ollama"
        ));
    }

    @GetMapping("/sample-logs")
    public ResponseEntity<List<LogEntry>> sampleLogs() {
        return ResponseEntity.ok(List.of(
                LogEntry.builder().timestamp("2024-01-15T10:23:45Z")
                        .service("payment-service").level("ERROR")
                        .message("Connection timeout to database after 30000ms")
                        .traceId("abc-123").build(),
                LogEntry.builder().timestamp("2024-01-15T10:23:46Z")
                        .service("order-service").level("ERROR")
                        .message("PaymentService unavailable - circuit breaker OPEN")
                        .traceId("abc-124").build(),
                LogEntry.builder().timestamp("2024-01-15T10:23:47Z")
                        .service("api-gateway").level("WARN")
                        .message("High response time: 8500ms for /api/orders")
                        .traceId("abc-125").build(),
                LogEntry.builder().timestamp("2024-01-15T10:23:48Z")
                        .service("inventory-service").level("ERROR")
                        .message("Database connection pool exhausted")
                        .traceId("abc-126").build(),
                LogEntry.builder().timestamp("2024-01-15T10:23:50Z")
                        .service("notification-service").level("WARN")
                        .message("Kafka consumer lag: 45000 messages behind")
                        .traceId("abc-127").build()
        ));
    }
}