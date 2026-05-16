package com.mphasis.incident.service;

import com.mphasis.incident.model.LogEntry;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class IngestionService {

    private static final Logger log = Logger.getLogger(IngestionService.class.getName());
    private final VectorStore vectorStore;

    public IngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public int ingestLogs(List<LogEntry> logs) {
        List<Document> documents = logs.stream()
                .map(l -> new Document(
                        String.format("[%s] SERVICE:%s LEVEL:%s MESSAGE:%s TRACE:%s",
                                l.getTimestamp(), l.getService(),
                                l.getLevel(), l.getMessage(),
                                l.getTraceId() != null ? l.getTraceId() : "N/A"),
                        Map.of("service", l.getService(), "level", l.getLevel())
                ))
                .collect(Collectors.toList());

        vectorStore.add(documents);
        log.info("Ingested " + documents.size() + " logs into pgvector");
        return documents.size();
    }

    public List<Document> searchSimilar(String query) {
        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(3)
                        .build()
        );
    }
}