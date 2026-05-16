package com.mphasis.incident.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import java.util.logging.Logger;

@Service
public class LLMRouterService {

    private static final Logger log = Logger.getLogger(LLMRouterService.class.getName());

    private final ChatClient groqClient;
    private final ChatClient ollamaClient;

    public LLMRouterService(
            @Qualifier("groqClient") ChatClient groqClient,
            @Qualifier("ollamaClient") ChatClient ollamaClient) {
        this.groqClient = groqClient;
        this.ollamaClient = ollamaClient;
    }

    public String route(String prompt, boolean sensitive) {
        if (sensitive) {
            log.info("Sensitive — routing to LOCAL Ollama");
            try {
                return ollamaClient.prompt().user(prompt).call().content();
            } catch (Exception e) {
                log.warning("Ollama unavailable, falling back to Groq: " + e.getMessage());
                return groqClient.prompt().user(prompt).call().content();
            }
        }
        log.info("General — routing to CLOUD Groq");
        return groqClient.prompt().user(prompt).call().content();
    }

    public Flux<String> routeStream(String prompt, boolean sensitive) {
        ChatClient client = sensitive ? ollamaClient : groqClient;
        return client.prompt()
                .user(prompt)
                .stream()
                .content()
                .onErrorResume(e -> {
                    log.warning("Stream error, falling back: " + e.getMessage());
                    return groqClient.prompt().user(prompt).stream().content();
                });
    }

    public String getLLMName(boolean sensitive) {
        return sensitive ? "Ollama (Local - Secure)" : "Groq (Cloud - Fast)";
    }
}