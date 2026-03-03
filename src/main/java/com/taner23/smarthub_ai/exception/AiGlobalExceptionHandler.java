package com.taner23.smarthub_ai.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class AiGlobalExceptionHandler {

    // 1. OpenAI Limit Hataları (Rate Limit)
    @ExceptionHandler(org.springframework.ai.retry.NonTransientAiException.class)
    public ResponseEntity<String> handleAiRateLimit(Exception e) {
        log.warn("AI API Limitine takıldık: {}", e.getMessage());
        return ResponseEntity.status(429)
                .body("Şu an çok fazla istek var. Lütfen 1 dakika sonra tekrar dene.");
    }

    // 2. Vektör Veritabanı Hataları
    @ExceptionHandler(org.springframework.dao.DataAccessException.class)
    public ResponseEntity<String> handleDatabaseError(Exception e) {
        log.error("Veritabanı veya Vektör Store hatası: ", e);
        return ResponseEntity.status(500)
                .body("Bilgi bankasına şu an ulaşılamıyor. Teknik ekip bilgilendirildi.");
    }

    // 3. Genel Beklenmedik Hatalar
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneralException(Exception e) {
        log.error("Beklenmedik bir hata oluştu: ", e);
        return ResponseEntity.status(500)
                .body("Sistemde bir aksaklık oluştu. Lütfen birazdan tekrar deneyin.");
    }
}
