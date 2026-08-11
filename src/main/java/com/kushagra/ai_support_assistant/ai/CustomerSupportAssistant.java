package com.kushagra.ai_support_assistant.ai;
/*These annotations tell LangChain4j how to build the prompt and manage the conversation.*/
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;


/**
 * LangChain4j AI Service contract. At runtime LangChain4j generates its
 * implementation, connects memory, retrieval, tools, and the chat model.
 */
public interface CustomerSupportAssistant {
    /** Answers a user message while automatically maintaining memory for its id. */
    @SystemMessage(fromResource = "prompts/system-prompt.txt")
    String answer(@MemoryId String conversationId, @UserMessage String message);


}

/*Runtime implementation

Somewhere in your configuration you'll have something like:

CustomerSupportAssistant assistant =
        AiServices.builder(CustomerSupportAssistant.class)
                .chatModel(chatModel)
                .chatMemoryProvider(...)
        .tools(...)
              .build();

When this runs:

        AiServices.builder(...)

LangChain4j creates a dynamic implementation of your interface.

Conceptually it's similar to:

public class CustomerSupportAssistantImpl
        implements CustomerSupportAssistant {

    @Override
    public String answer(String conversationId, String message) {

        // Build prompt

        // Retrieve memory

        // Retrieve documents

        // Call tools

        // Send request to LLM

        // Return answer
    }
}

You never write this class yourself.*/
