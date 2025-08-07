package com.incidentreporter.controller;

import com.incidentreporter.service.LLMService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*")  // Allow frontend to talk to this API
public class LLMController {

    private final LLMService llmService;

    @Autowired
    public LLMController(LLMService llmService) {
        this.llmService = llmService;
    }

    @PostMapping("/analyze")
    public String analyzeIncident(@RequestBody LLMRequest request) {
        return llmService.analyzeIncident(request.getMessage());
    }
}
