package com.udea.reportservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Recommendation {
    private String type;
    private String message;
    private String currentPercentage;
    private String recommendedPercentage;
    private String category;
    private List<String> suggestions;
}
