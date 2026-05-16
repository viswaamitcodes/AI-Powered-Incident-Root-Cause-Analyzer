package com.mphasis.incident.config;

import com.mphasis.incident.service.IncidentToolService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class LLMConfig {

    @Bean
    @Primary
    public EmbeddingModel embeddingModel(OllamaEmbeddingModel ollamaEmbeddingModel) {
        return ollamaEmbeddingModel;
    }

    @Bean
    @Primary
    @Qualifier("groqClient")
    public ChatClient groqChatClient(OpenAiChatModel openAiChatModel,
                                     IncidentToolService toolService) {
        return ChatClient.builder(openAiChatModel)
                .defaultSystem("""
                You are an expert SRE specializing in incident analysis.
                You have access to tools to query log data programmatically.
                ALWAYS use tools to gather evidence before making conclusions.
                Use tools in this order:
                1. getFailureTimeline — understand sequence of events
                2. getErrorFrequency — find most affected service
                3. getErrorLogs — examine critical failures
                4. lookupKnownIssues — check knowledge base
                5. searchHistoricalIncidents — find similar past incidents
                Base ALL conclusions on tool results, not assumptions.
                """)
                .defaultTools(toolService)
                .build();
    }

    @Bean
    @Qualifier("ollamaClient")
    public ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel,
                                       IncidentToolService toolService) {
        return ChatClient.builder(ollamaChatModel)
                .defaultSystem("""
                You are an expert SRE specializing in incident analysis.
                You have access to tools to query log data.
                Use tools to gather evidence before making conclusions.
                """)
                .defaultTools(toolService)
                .build();
    }
}