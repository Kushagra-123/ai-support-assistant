package com.kushagra.ai_support_assistant.config;


import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Typed settings for model providers, retrieval, and chat memory. Keeping these
 * outside services makes replacing Ollama or the vector store straightforward.
 */
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Ollama ollama = new Ollama();
    private final ChatMemory chatMemory = new ChatMemory();
    private final Rag rag = new Rag();

    public Ollama getOllama() { return ollama; }
    public ChatMemory getChatMemory() { return chatMemory; }
    public Rag getRag() { return rag; }

    public static class Ollama {
        private String baseUrl;
        private String chatModel;
        private String embeddingModel;
        private Duration timeout;
        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public String getChatModel() { return chatModel; }
        public void setChatModel(String chatModel) { this.chatModel = chatModel; }
        public String getEmbeddingModel() { return embeddingModel; }
        public void setEmbeddingModel(String embeddingModel) { this.embeddingModel = embeddingModel; }
        public Duration getTimeout() { return timeout; }
        public void setTimeout(Duration timeout) { this.timeout = timeout; }
    }

    public static class ChatMemory {
        private int maxMessages;
        public int getMaxMessages() { return maxMessages; }
        public void setMaxMessages(int maxMessages) { this.maxMessages = maxMessages; }
    }

    public static class Rag {
        private int maxResults;
        private double minScore;
        public int getMaxResults() { return maxResults; }
        public void setMaxResults(int maxResults) { this.maxResults = maxResults; }
        public double getMinScore() { return minScore; }
        public void setMinScore(double minScore) { this.minScore = minScore; }
    }
}

