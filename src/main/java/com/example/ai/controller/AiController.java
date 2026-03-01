package com.example.ai.controller;

import com.example.ai.service.AiAssistantService;
import com.example.ai.service.IngestionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AiController {

    private final AiAssistantService assistantService;

    private final IngestionService ingestionService;

    public AiController(AiAssistantService assistantService,
                        IngestionService ingestionService) {
        this.assistantService = assistantService;
        this.ingestionService = ingestionService;
    }

    @GetMapping("/api/ai/ask")
    public String ask(@RequestParam String question) {
        return assistantService.ask(question);
        //return null;
    }

    // Optional: trigger ingestion manually
    @GetMapping("/api/ai/ingest")
    public String ingestDocs() {
        try {
            ingestionService.ingestAllDocs();
            return "Ingestion completed successfully!";
        } catch (Exception e) {
            return "Ingestion failed: " + e.getMessage();
        }
    }
}