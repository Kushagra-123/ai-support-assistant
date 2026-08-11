package com.kushagra.ai_support_assistant.config;

import com.kushagra.ai_support_assistant.ai.CustomerSupportAssistant;
import com.kushagra.ai_support_assistant.tools.CalculatorTool;
import com.kushagra.ai_support_assistant.tools.DateTool;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures and wires all LangChain4j components required by the AI application,
 * including the LLM, embeddings, vector store, RAG retriever, memory, and tools.
 */
@Configuration
public class LangChainConfig {

    private static final Logger log =
            LoggerFactory.getLogger(LangChainConfig.class);


    // Creates a ChatModel that connects our application to the Ollama-hosted LLM.
    @Bean
    ChatModel chatModel(AppProperties properties) {

        return OllamaChatModel.builder()
                .baseUrl(properties.getOllama().getBaseUrl())
                .modelName(properties.getOllama().getChatModel())
                .timeout(properties.getOllama().getTimeout())
                .build();
    }


    // Creates the embedding model used to convert text into vector representations.
    @Bean
    EmbeddingModel embeddingModel(AppProperties properties) {

        return OllamaEmbeddingModel.builder()
                .baseUrl(properties.getOllama().getBaseUrl())
                .modelName(properties.getOllama().getEmbeddingModel())
                .timeout(properties.getOllama().getTimeout())
                .build();
    }


    // Creates the vector store where document embeddings and their text chunks are stored.
    @Bean
    EmbeddingStore embeddingStore() {

        // In-memory storage is suitable for local development but data is lost on restart.
        return new InMemoryEmbeddingStore<>();
    }


    // Creates a chat memory that keeps a limited window of previous conversation messages.
    @Bean
    ChatMemory chatMemory(AppProperties properties) {

        return MessageWindowChatMemory.withMaxMessages(
                properties.getChatMemory().getMaxMessages()
        );
    }


    // Creates the RAG retriever that searches the vector store for relevant document chunks.
    @Bean
    ContentRetriever contentRetriever(
            EmbeddingStore store,
            EmbeddingModel model,
            AppProperties properties) {

        // Configures how many chunks to retrieve and the minimum similarity score required.
        ContentRetriever delegate =
                EmbeddingStoreContentRetriever.builder()
                        .embeddingStore(store)
                        .embeddingModel(model)
                        .maxResults(properties.getRag().getMaxResults())
                        .minScore(properties.getRag().getMinScore())
                        .build();

        // Wraps the retriever to log how many relevant chunks were retrieved.
        return query -> {

            List<dev.langchain4j.rag.content.Content> contents =
                    delegate.retrieve(query);

            log.info(
                    "RAG retrieved {} document chunks",
                    contents.size()
            );

            return contents;
        };
    }


    // Creates our AI assistant and connects the LLM, RAG, memory, and custom tools.
    @Bean
    CustomerSupportAssistant customerSupportAssistant(
            ChatModel chatModel,
            ContentRetriever contentRetriever,
            AppProperties properties,
            CalculatorTool calculatorTool,
            DateTool dateTool) {

        return AiServices.builder(CustomerSupportAssistant.class)

                // Connects the assistant to the configured LLM.
                .chatModel(chatModel)

                // Creates separate conversation memory for each memory/user ID.
                .chatMemoryProvider(
                        memoryId -> MessageWindowChatMemory.withMaxMessages(
                                properties.getChatMemory().getMaxMessages()
                        )
                )

                // Enables RAG so the assistant can retrieve relevant document information.
                .contentRetriever(contentRetriever)

                // Registers tools that the LLM can invoke when required.
                .tools(calculatorTool, dateTool)

                .build();
    }
}

