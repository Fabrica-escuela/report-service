package com.udea.reportservice.domain.gateway;

import com.udea.reportservice.domain.model.CategoryExpense;

import java.math.BigDecimal;
import java.util.List;

public interface FinancialDataGateway {
    BigDecimal getTotalIncome(Long userId, int year, int month);
    BigDecimal getTotalExpense(Long userId, int year, int month);
    List<CategoryExpense> getExpensesByCategory(Long userId, int year, int month);
}
