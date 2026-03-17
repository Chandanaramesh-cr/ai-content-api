package com.aiapi.controller;

import com.aiapi.dto.*;
import com.aiapi.model.*;
import com.aiapi.service.ContentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/content")
public class ContentController {

    private static final Logger log = LoggerFactory.getLogger(ContentController.class);
    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    /**
     * Generate content from a prompt.
     * POST /api/v1/content/generate
     */
    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<GeneratedContent>> generate(
            @Valid @RequestBody GenerateRequest request) {

        long start = System.currentTimeMillis();
        log.info("POST /generate | prompt length={}", request.getPrompt().length());

        GeneratedContent result = contentService.generateContent(request);
        long duration = System.currentTimeMillis() - start;

        return ResponseEntity.ok(ApiResponse.success(result, "Content generated successfully", duration));
    }

    /**
     * Summarize a block of text.
     * POST /api/v1/content/summarize
     */
    @PostMapping("/summarize")
    public ResponseEntity<ApiResponse<ContentSummary>> summarize(
            @Valid @RequestBody SummarizeRequest request) {

        long start = System.currentTimeMillis();
        log.info("POST /summarize | text length={}", request.getText().length());

        ContentSummary result = contentService.summarizeContent(request);
        long duration = System.currentTimeMillis() - start;

        return ResponseEntity.ok(ApiResponse.success(result, "Text summarized successfully", duration));
    }

    /**
     * Classify text into a category.
     * POST /api/v1/content/classify
     */
    @PostMapping("/classify")
    public ResponseEntity<ApiResponse<ClassificationResult>> classify(
            @Valid @RequestBody ClassifyRequest request) {

        long start = System.currentTimeMillis();
        log.info("POST /classify | text length={}", request.getText().length());

        ClassificationResult result = contentService.classifyContent(request);
        long duration = System.currentTimeMillis() - start;

        return ResponseEntity.ok(ApiResponse.success(result, "Text classified successfully", duration));
    }

    /**
     * Health check.
     * GET /api/v1/content/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("AI Content API is running", "OK", 0));
    }
}
