package com.aiapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

// ── Generate Request ──────────────────────────────────────────────────────────

@Data
public class GenerateRequest {

    @NotBlank(message = "Prompt cannot be blank")
    @Size(min = 3, max = 2000, message = "Prompt must be between 3 and 2000 characters")
    private String prompt;

    private String tone = "professional";   // professional, casual, creative
    private Integer maxTokens = 500;
    private Double temperature = 0.7;
}
