package com.kushagra.ai_support_assistant.controller;

import com.kushagra.ai_support_assistant.service.ChatService;
import com.kushagra.ai_support_assistant.model.ChatRequest;
import com.kushagra.ai_support_assistant.model.ChatResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService){
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request){
        return  ResponseEntity.ok(new ChatResponse(chatService.answer(request.message())));
    }
}
