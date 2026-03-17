package com.aiapi.service;

import com.aiapi.exception.AiServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

@Service
public class OpenAiService {

    private static final Logger log = LoggerFactory.getLogger(OpenAiService.class);
    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";
    private static final String DEFAULT_MODEL = "gpt-3.5-turbo";

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${openai.api.key}")
    private String apiKey;

    public OpenAiService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.baseUrl(OPENAI_URL).build();
        this.objectMapper = objectMapper;
    }

    /**
     * Call the OpenAI Chat Completions API.
     *
     * @param systemPrompt  The system instruction for the LLM
     * @param userPrompt    The user message / task
     * @param maxTokens     Maximum tokens in response
     * @param temperature   Sampling temperature (0.0 = deterministic, 1.0 = creative)
     * @return              Generated text response
     */
    public String complete(String systemPrompt, String userPrompt, int maxTokens, double temperature) {
        log.info("Calling OpenAI API | maxTokens={} temperature={}", maxTokens, temperature);

        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", DEFAULT_MODEL);
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("temperature", temperature);

        ArrayNode messages = requestBody.putArray("messages");

        ObjectNode systemMsg = objectMapper.createObjectNode();
        systemMsg.put("role", "system");
        systemMsg.put("content", systemPrompt);
        messages.add(systemMsg);

        ObjectNode userMsg = objectMapper.createObjectNode();
        userMsg.put("role", "user");
        userMsg.put("content", userPrompt);
        messages.add(userMsg);

        try {
            String responseBody = webClient.post()
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(responseBody);
            String content = root
                    .path("choices").get(0)
                    .path("message")
                    .path("content")
                    .asText();

            log.info("OpenAI response received | length={}", content.length());
            return content.trim();

        } catch (WebClientResponseException e) {
            log.error("OpenAI API error: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new AiServiceException("OpenAI API error: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error calling OpenAI: {}", e.getMessage());
            throw new AiServiceException("Failed to get AI response: " + e.getMessage());
        }
    }
}
