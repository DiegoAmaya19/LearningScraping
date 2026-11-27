package com.scraping.scraping.controller;

import java.io.IOException;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.scraping.scraping.service.dowloadService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api")
@AllArgsConstructor
public class mainCotroller {

    private final dowloadService extractorService;

    @GetMapping(value = "/preview", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> preview(@RequestParam String url) {
        try {
            String cleanText = extractorService.extractCleanText(url);
            return ResponseEntity.ok(Map.of(
                    "url", url,
                    "length", cleanText.length(),
                    "text", cleanText));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "No fue posible obtener la página",
                    "detail", e.getMessage()));
        }
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello World!";
    }

}
