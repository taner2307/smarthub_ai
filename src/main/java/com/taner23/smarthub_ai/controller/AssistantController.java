package com.taner23.smarthub_ai.controller;

import com.taner23.smarthub_ai.service.KnowledgeService;
import com.taner23.smarthub_ai.service.SmartHubAssistantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/assistant")
@RequiredArgsConstructor
public class AssistantController {

    private final KnowledgeService knowledgeService;
    private final SmartHubAssistantService smartHubAssistantService;

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file) {
        knowledgeService.ingestPdf(file.getResource());
        return "PDF hafızaya alındı!";
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String query) {
        return smartHubAssistantService.askFromPdf(query);
    }

}
