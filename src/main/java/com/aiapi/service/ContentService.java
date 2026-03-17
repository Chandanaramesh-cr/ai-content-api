package com.aiapi.service;

import com.aiapi.dto.ClassifyRequest;
import com.aiapi.dto.GenerateRequest;
import com.aiapi.dto.SummarizeRequest;
import com.aiapi.model.ClassificationResult;
import com.aiapi.model.ContentSummary;
import com.aiapi.model.GeneratedContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContentService {

    private static final Logger log = LoggerFactory.getLogger(ContentService.class);
    private final OpenAiService openAiService;

    public ContentService(OpenAiService openAiService) {
        this.openAiService = openAiService;
    }

    // ── Generate Content ──────────────────────────────────────────────────────

    public GeneratedContent generateContent(GenerateRequest request) {
        log.info("Generating content | tone={}", request.getTone());

        String systemPrompt = buildGenerationSystemPrompt(request.getTone());
        String generatedText = openAiService.complete(
                systemPrompt,
                request.getPrompt(),
                request.getMaxTokens(),
                request.getTemperature()
        );

        return GeneratedContent.builder()
                .prompt(request.getPrompt())
                .generatedText(generatedText)
                .tone(request.getTone())
                .tokensUsed(estimateTokens(generatedText))
                .build();
    }

    private String buildGenerationSystemPrompt(String tone) {
        return switch (tone.toLowerCase()) {
            case "casual"     -> "You are a friendly, conversational content writer. Write in a casual, approachable tone.";
            case "creative"   -> "You are a creative writer with a vivid imagination. Write engaging, imaginative content.";
            case "technical"  -> "You are a technical writer. Be precise, clear, and use appropriate technical terminology.";
            default           -> "You are a professional content writer. Write clear, polished, and professional content.";
        };
    }

    // ── Summarize Content ─────────────────────────────────────────────────────

    public ContentSummary summarizeContent(SummarizeRequest request) {
        log.info("Summarizing content | style={}", request.getStyle());

        String systemPrompt = buildSummarizationSystemPrompt(request.getStyle(), request.getMaxSentences());
        String summary = openAiService.complete(systemPrompt, request.getText(), 500, 0.3);

        return ContentSummary.builder()
                .originalText(request.getText())
                .summary(summary)
                .style(request.getStyle())
                .originalWordCount(countWords(request.getText()))
                .summaryWordCount(countWords(summary))
                .build();
    }

    private String buildSummarizationSystemPrompt(String style, int maxSentences) {
        return switch (style.toLowerCase()) {
            case "bullet_points"  -> String.format(
                    "Summarize the following text into %d concise bullet points. Start each with '•'.", maxSentences);
            case "one_sentence"   -> "Summarize the following text in exactly one clear sentence.";
            default               -> String.format(
                    "Summarize the following text in %d sentences or fewer as a paragraph.", maxSentences);
        };
    }

    // ── Classify Content ──────────────────────────────────────────────────────

    public ClassificationResult classifyContent(ClassifyRequest request) {
        log.info("Classifying content | categories={}", request.getCategories());

        String categoriesStr = String.join(", ", request.getCategories());
        String systemPrompt = String.format(
                """
                You are a text classification expert.
                Classify the given text into EXACTLY ONE of these categories: %s
                
                Respond in this exact format:
                CATEGORY: [category name]
                CONFIDENCE: [0.0 to 1.0]
                REASONING: [one sentence explanation]
                """, categoriesStr);

        String response = openAiService.complete(systemPrompt, request.getText(), 200, 0.1);

        return parseClassificationResponse(response, request.getText(), request.getCategories());
    }

    private ClassificationResult parseClassificationResponse(
            String response, String text, List<String> categories) {

        String category = "Other";
        double confidence = 0.5;
        String reasoning = "";

        for (String line : response.split("\n")) {
            if (line.startsWith("CATEGORY:")) {
                category = line.replace("CATEGORY:", "").trim();
            } else if (line.startsWith("CONFIDENCE:")) {
                try {
                    confidence = Double.parseDouble(line.replace("CONFIDENCE:", "").trim());
                } catch (NumberFormatException ignored) {}
            } else if (line.startsWith("REASONING:")) {
                reasoning = line.replace("REASONING:", "").trim();
            }
        }

        return ClassificationResult.builder()
                .text(text.length() > 200 ? text.substring(0, 200) + "..." : text)
                .predictedCategory(category)
                .confidence(confidence)
                .reasoning(reasoning)
                .availableCategories(categories)
                .build();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private int countWords(String text) {
        return text.trim().split("\\s+").length;
    }

    private int estimateTokens(String text) {
        return (int) (text.length() / 4.0);
    }
}
