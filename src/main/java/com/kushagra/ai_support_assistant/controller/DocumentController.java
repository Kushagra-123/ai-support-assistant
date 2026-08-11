package com.kushagra.ai_support_assistant.controller;

import com.kushagra.ai_support_assistant.model.DocumentLoadResponse;
import com.kushagra.ai_support_assistant.service.DocumentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService){
        this.documentService = documentService;
    }

    @PostMapping("/load")
    public ResponseEntity<DocumentLoadResponse> load(){
        return ResponseEntity.ok(documentService.loadDocuments());
    }
}
