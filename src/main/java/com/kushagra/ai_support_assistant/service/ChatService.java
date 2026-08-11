package com.kushagra.ai_support_assistant.service;

import com.kushagra.ai_support_assistant.ai.CustomerSupportAssistant;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;

/**
 * Coordinates an HTTP chat request with the LangChain4j AI-service implementation.
 */
@Service
public class ChatService {

    // Logger used to track incoming requests and execution time.
    private static final Logger log =
            LoggerFactory.getLogger(ChatService.class);

    // Conversation ID used by LangChain4j to maintain chat memory for this conversation.
    // In a multi-user application, this can be replaced with a unique user/session ID.
    private static final String DEFAULT_CONVERSATION_ID = "default";

    private final CustomerSupportAssistant assistant;

    // Injects the LangChain4j AI assistant into the service.
    public ChatService(CustomerSupportAssistant assistant) {
        this.assistant = assistant;
    }

    // Processes the user's message by forwarding it to the AI assistant.
    public String answer(String message) {

        // Records the start time to measure the total processing time.
        long startedAt = System.nanoTime();

        // Logs the length of the incoming question without logging the actual user message.
        log.info(
                "Received chat question ({} characters)",
                message.length()
        );

        try {

            // Sends the conversation ID and user message to the LangChain4j AI assistant.
            return assistant.answer(
                    DEFAULT_CONVERSATION_ID,
                    message
            );

        } finally {

            // Logs how long the complete AI request took, even if an exception occurs.
            log.info(
                    "Chat request completed in {} ms",
                    (System.nanoTime() - startedAt) / 1_000_000
            );
        }
    }
}
