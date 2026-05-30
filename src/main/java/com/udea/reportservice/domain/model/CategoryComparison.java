package com.udea.reportservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryComparison {
    private Long categoryId;
    private String categoryName;
    private BigDecimal amountMonth1;
    private BigDecimal amountMonth2;
    private BigDecimal difference;
    private boolean increased;
}
