package com.aiapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SummarizeRequest {

    @NotBlank(message = "Text cannot be blank")
    @Size(min = 10, max = 10000, message = "Text must be between 10 and 10000 characters")
    private String text;

    private String style = "bullet_points";   // bullet_points, paragraph, one_sentence
    private Integer maxSentences = 5;
}
