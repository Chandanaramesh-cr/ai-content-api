package com.aiapi.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeneratedContent {
    private String prompt;
    private String generatedText;
    private String tone;
    private int tokensUsed;
}
