package com.aiapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

@Data
public class ClassifyRequest {

    @NotBlank(message = "Text cannot be blank")
    @Size(min = 3, max = 5000)
    private String text;

    private List<String> categories = List.of(
        "Technology", "Business", "Science", "Health",
        "Politics", "Entertainment", "Sports", "Other"
    );
}
