package com.udea.reportservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyReport {
    private int year;
    private int month;
    private BigDecimal totalExpense;
    private List<CategoryExpense> distribution;
    private List<CategoryExpense> topCategories;
}
