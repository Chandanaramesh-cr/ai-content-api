package com.aiapi;

import com.aiapi.dto.ClassifyRequest;
import com.aiapi.dto.GenerateRequest;
import com.aiapi.dto.SummarizeRequest;
import com.aiapi.model.ClassificationResult;
import com.aiapi.model.ContentSummary;
import com.aiapi.model.GeneratedContent;
import com.aiapi.service.ContentService;
import com.aiapi.service.OpenAiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContentServiceTest {

    @Mock
    private OpenAiService openAiService;

    @InjectMocks
    private ContentService contentService;

    @BeforeEach
    void setUp() {
        when(openAiService.complete(anyString(), anyString(), anyInt(), anyDouble()))
                .thenReturn("Mock AI response for testing purposes.");
    }

    // ── Generate Tests ────────────────────────────────────────────────────────

    @Test
    void generateContent_returnsResult() {
        GenerateRequest request = new GenerateRequest();
        request.setPrompt("Write a product description for a laptop");
        request.setTone("professional");
        request.setMaxTokens(300);
        request.setTemperature(0.7);

        GeneratedContent result = contentService.generateContent(request);

        assertNotNull(result);
        assertEquals("Write a product description for a laptop", result.getPrompt());
        assertFalse(result.getGeneratedText().isEmpty());
        assertEquals("professional", result.getTone());
    }

    @Test
    void generateContent_casualTone_returnsResult() {
        GenerateRequest request = new GenerateRequest();
        request.setPrompt("Write about our new app");
        request.setTone("casual");

        GeneratedContent result = contentService.generateContent(request);

        assertNotNull(result);
        assertEquals("casual", result.getTone());
    }

    // ── Summarize Tests ───────────────────────────────────────────────────────

    @Test
    void summarizeContent_bulletPoints_returnsResult() {
        SummarizeRequest request = new SummarizeRequest();
        request.setText("This is a long text about artificial intelligence. ".repeat(10));
        request.setStyle("bullet_points");
        request.setMaxSentences(5);

        ContentSummary result = contentService.summarizeContent(request);

        assertNotNull(result);
        assertEquals("bullet_points", result.getStyle());
        assertTrue(result.getOriginalWordCount() > 0);
        assertTrue(result.getSummaryWordCount() > 0);
    }

    @Test
    void summarizeContent_paragraph_returnsResult() {
        SummarizeRequest request = new SummarizeRequest();
        request.setText("Artificial intelligence is transforming every industry. ".repeat(5));
        request.setStyle("paragraph");

        ContentSummary result = contentService.summarizeContent(request);

        assertNotNull(result);
        assertFalse(result.getSummary().isEmpty());
    }

    // ── Classify Tests ────────────────────────────────────────────────────────

    @Test
    void classifyContent_returnsValidCategory() {
        when(openAiService.complete(anyString(), anyString(), anyInt(), anyDouble()))
                .thenReturn("CATEGORY: Technology\nCONFIDENCE: 0.95\nREASONING: The text discusses AI and ML topics.");

        ClassifyRequest request = new ClassifyRequest();
        request.setText("Machine learning models are revolutionizing data analysis.");
        request.setCategories(List.of("Technology", "Business", "Science", "Other"));

        ClassificationResult result = contentService.classifyContent(request);

        assertNotNull(result);
        assertEquals("Technology", result.getPredictedCategory());
        assertEquals(0.95, result.getConfidence(), 0.001);
        assertFalse(result.getReasoning().isEmpty());
    }

    @Test
    void classifyContent_invalidResponse_returnsDefault() {
        when(openAiService.complete(anyString(), anyString(), anyInt(), anyDouble()))
                .thenReturn("Unable to classify");

        ClassifyRequest request = new ClassifyRequest();
        request.setText("Some ambiguous text.");

        ClassificationResult result = contentService.classifyContent(request);

        assertNotNull(result);
        assertNotNull(result.getPredictedCategory());
    }
}
