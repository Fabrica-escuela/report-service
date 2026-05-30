package com.udea.reportservice.domain.gateway;

import com.udea.reportservice.domain.model.CategoryExpense;

import java.util.List;

public interface ExpenseReportGateway {
    List<CategoryExpense> getExpensesByCategory(Long userId, int year, int month);
}
