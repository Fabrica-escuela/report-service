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
public class ComparisonReport {
    private int year1;
    private int month1;
    private int year2;
    private int month2;
    private List<CategoryComparison> comparisons;
}
