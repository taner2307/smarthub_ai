package com.taner23.smarthub_ai.controller;

import com.taner23.smarthub_ai.dto.AiResponseDTO;
import com.taner23.smarthub_ai.service.KnowledgeService;
import com.taner23.smarthub_ai.service.SmartHubAssistantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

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

    @GetMapping(value = "/ask")
    public ResponseEntity<AiResponseDTO> ask(@RequestParam String chatId, @RequestParam String query) {
        AiResponseDTO responseDTO = smartHubAssistantService.askFromPdf(chatId, query);
        return ResponseEntity.ok(responseDTO);
    }

}
