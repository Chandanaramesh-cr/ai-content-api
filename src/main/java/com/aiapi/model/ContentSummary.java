package com.aiapi.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentSummary {
    private String originalText;
    private String summary;
    private String style;
    private int originalWordCount;
    private int summaryWordCount;
}
