package com.aiapi.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassificationResult {
    private String text;
    private String predictedCategory;
    private double confidence;
    private String reasoning;
    private List<String> availableCategories;
}
