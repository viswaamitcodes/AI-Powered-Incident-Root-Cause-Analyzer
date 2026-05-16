package com.mphasis.incident.model;

public class LogEntry {
    private String timestamp;
    private String service;
    private String level;
    private String message;
    private String traceId;

    public LogEntry() {}

    public LogEntry(String timestamp, String service, String level,
                    String message, String traceId) {
        this.timestamp = timestamp;
        this.service = service;
        this.level = level;
        this.message = message;
        this.traceId = traceId;
    }

    // Getters
    public String getTimestamp() { return timestamp; }
    public String getService() { return service; }
    public String getLevel() { return level; }
    public String getMessage() { return message; }
    public String getTraceId() { return traceId; }

    // Setters
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public void setService(String service) { this.service = service; }
    public void setLevel(String level) { this.level = level; }
    public void setMessage(String message) { this.message = message; }
    public void setTraceId(String traceId) { this.traceId = traceId; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String timestamp;
        private String service;
        private String level;
        private String message;
        private String traceId;

        public Builder timestamp(String timestamp) { this.timestamp = timestamp; return this; }
        public Builder service(String service) { this.service = service; return this; }
        public Builder level(String level) { this.level = level; return this; }
        public Builder message(String message) { this.message = message; return this; }
        public Builder traceId(String traceId) { this.traceId = traceId; return this; }
        public LogEntry build() {
            return new LogEntry(timestamp, service, level, message, traceId);
        }
    }
}