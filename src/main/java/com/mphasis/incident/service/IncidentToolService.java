package com.mphasis.incident.service;

import com.mphasis.incident.model.LogEntry;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class IncidentToolService {

    private final IngestionService ingestionService;
    private List<LogEntry> currentLogs;
    private final List<String> toolCallLog = new ArrayList<>();

    public IncidentToolService(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    public void setCurrentLogs(List<LogEntry> logs) {
        this.currentLogs = logs;
        this.toolCallLog.clear();
    }

    public List<String> getToolCallLog() {
        return new ArrayList<>(toolCallLog);
    }

    private void logCall(String toolName, String result) {
        toolCallLog.add("TOOL:" + toolName + "|" + result.substring(0, Math.min(80, result.length())));
    }

    // ── Compute system metrics from logs ──────────────────
    public Map<String, String> computeSystemMetrics() {
        if (currentLogs == null) return Map.of();

        long errorCount = currentLogs.stream()
                .filter(l -> "ERROR".equals(l.getLevel())).count();
        long warnCount = currentLogs.stream()
                .filter(l -> "WARN".equals(l.getLevel())).count();
        long totalLogs = currentLogs.size();

        // Most affected service
        Map<String, Long> freq = currentLogs.stream()
                .filter(l -> "ERROR".equals(l.getLevel()))
                .collect(Collectors.groupingBy(LogEntry::getService, Collectors.counting()));
        String mostAffected = freq.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("unknown");

        // Unique services
        long servicesAffected = currentLogs.stream()
                .map(LogEntry::getService).distinct().count();

        // Time span
        String firstTime = currentLogs.stream()
                .map(LogEntry::getTimestamp).min(String::compareTo)
                .map(t -> t.substring(11, 19)).orElse("--");
        String lastTime = currentLogs.stream()
                .map(LogEntry::getTimestamp).max(String::compareTo)
                .map(t -> t.substring(11, 19)).orElse("--");

        // Error rate
        String errorRate = totalLogs > 0 ?
                String.format("%.0f%%", (errorCount * 100.0 / totalLogs)) : "0%";

        // Tool calls count
        String toolCalls = String.valueOf(toolCallLog.size());

        return Map.of(
                "errorCount", String.valueOf(errorCount),
                "warnCount", String.valueOf(warnCount),
                "totalLogs", String.valueOf(totalLogs),
                "mostAffected", mostAffected,
                "servicesAffected", String.valueOf(servicesAffected),
                "firstEvent", firstTime,
                "lastEvent", lastTime,
                "errorRate", errorRate,
                "toolCallsMade", toolCalls
        );
    }

    // ── Tool 1 ────────────────────────────────────────────
    @Tool(description = "Search historical incidents similar to a given pattern.")
    public String searchHistoricalIncidents(String pattern) {
        List<Document> results = ingestionService.searchSimilar(pattern);
        String result = results.isEmpty() ?
                "No similar historical incidents found" :
                results.size() + " similar incidents found:\n" +
                        results.stream().map(Document::getText)
                                .collect(Collectors.joining("\n---\n"));
        logCall("searchHistoricalIncidents", result);
        return result;
    }

    // ── Tool 2 ────────────────────────────────────────────
    @Tool(description = "Get all ERROR level logs from the current incident.")
    public String getErrorLogs() {
        if (currentLogs == null) return "No logs available";
        String result = currentLogs.stream()
                .filter(l -> "ERROR".equals(l.getLevel()))
                .map(l -> "[" + l.getTimestamp() + "] " +
                        l.getService() + ": " + l.getMessage())
                .collect(Collectors.joining("\n"));
        logCall("getErrorLogs", result.isEmpty() ? "No errors found" : result);
        return result.isEmpty() ? "No ERROR logs found" : result;
    }

    // ── Tool 3 ────────────────────────────────────────────
    @Tool(description = "Get all WARN level logs from the current incident.")
    public String getWarnLogs() {
        if (currentLogs == null) return "No logs available";
        String result = currentLogs.stream()
                .filter(l -> "WARN".equals(l.getLevel()))
                .map(l -> "[" + l.getTimestamp() + "] " +
                        l.getService() + ": " + l.getMessage())
                .collect(Collectors.joining("\n"));
        logCall("getWarnLogs", result.isEmpty() ? "No warnings found" : result);
        return result.isEmpty() ? "No WARN logs found" : result;
    }

    // ── Tool 4 ────────────────────────────────────────────
    @Tool(description = "Get all logs for a specific service name.")
    public String getLogsForService(String serviceName) {
        if (currentLogs == null) return "No logs available";
        String result = currentLogs.stream()
                .filter(l -> l.getService().toLowerCase()
                        .contains(serviceName.toLowerCase()))
                .map(l -> "[" + l.getLevel() + "] " + l.getMessage())
                .collect(Collectors.joining("\n"));
        logCall("getLogsForService:" + serviceName,
                result.isEmpty() ? "No logs for " + serviceName : result);
        return result.isEmpty() ? "No logs for: " + serviceName : result;
    }

    // ── Tool 5 ────────────────────────────────────────────
    @Tool(description = "Look up known issues and solutions for a specific error message.")
    public String lookupKnownIssues(String errorMessage) {
        Map<String, String> kb = new LinkedHashMap<>();
        kb.put("connection timeout",
                "KNOWN: DB connection timeout → pool exhaustion or network issue\n" +
                        "FIX: increase pool size, check DB CPU, add retry logic");
        kb.put("circuit breaker",
                "KNOWN: Circuit breaker open → downstream failure\n" +
                        "FIX: check downstream health, review timeout config");
        kb.put("outofmemory",
                "KNOWN: JVM OutOfMemoryError → memory leak or small heap\n" +
                        "FIX: increase -Xmx, profile heap, check for leaks");
        kb.put("kafka consumer lag",
                "KNOWN: Kafka consumer lag → slow processing or consumer crash\n" +
                        "FIX: scale consumers, optimize batch processing");
        kb.put("sql injection",
                "KNOWN: SQL injection attempt → security breach\n" +
                        "FIX: block IP, audit WAF rules, review input validation");
        kb.put("rate limit",
                "KNOWN: Rate limit exceeded → DDoS or traffic spike\n" +
                        "FIX: block source, review rate config, check attack patterns");
        kb.put("pool exhausted",
                "KNOWN: Connection pool exhausted → too many concurrent requests\n" +
                        "FIX: increase pool size, add connection timeout, scale DB");

        String lower = errorMessage.toLowerCase();
        for (Map.Entry<String, String> entry : kb.entrySet()) {
            if (lower.contains(entry.getKey())) {
                logCall("lookupKnownIssues", entry.getValue());
                return entry.getValue();
            }
        }
        String result = "No known issue pattern matched for: " + errorMessage;
        logCall("lookupKnownIssues", result);
        return result;
    }

    // ── Tool 6 ────────────────────────────────────────────
    @Tool(description = "Get a timeline of when each service first reported errors.")
    public String getFailureTimeline() {
        if (currentLogs == null) return "No logs available";
        String result = currentLogs.stream()
                .filter(l -> "ERROR".equals(l.getLevel()) || "WARN".equals(l.getLevel()))
                .sorted(Comparator.comparing(LogEntry::getTimestamp))
                .map(l -> l.getTimestamp().substring(11, 19) +
                        " | " + String.format("%-8s", l.getLevel()) +
                        " | " + String.format("%-30s", l.getService()) +
                        " | " + l.getMessage().substring(0, Math.min(50, l.getMessage().length())))
                .collect(Collectors.joining("\n"));
        logCall("getFailureTimeline", result);
        return result.isEmpty() ? "No failure events found" : result;
    }

    // ── Tool 7 ────────────────────────────────────────────
    @Tool(description = "Count error frequency per service to find most affected.")
    public String getErrorFrequency() {
        if (currentLogs == null) return "No logs available";
        Map<String, Long> freq = currentLogs.stream()
                .filter(l -> "ERROR".equals(l.getLevel()))
                .collect(Collectors.groupingBy(LogEntry::getService, Collectors.counting()));
        if (freq.isEmpty()) {
            logCall("getErrorFrequency", "No errors found");
            return "No ERROR logs found";
        }
        String result = freq.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> e.getKey() + " → " + e.getValue() + " error(s)")
                .collect(Collectors.joining("\n"));
        logCall("getErrorFrequency", result);
        return result;
    }
}