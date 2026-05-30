package com.udea.reportservice.infrastructure.driven.persistence.adapter;

import com.udea.reportservice.domain.gateway.FinancialDataGateway;
import com.udea.reportservice.domain.model.CategoryExpense;
import com.udea.reportservice.infrastructure.driven.persistence.repository.ExpenseReportJpaRepository;
import com.udea.reportservice.infrastructure.driven.persistence.repository.IncomeReportJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class FinancialDataAdapter implements FinancialDataGateway {

    private final IncomeReportJpaRepository incomeRepository;
    private final ExpenseReportJpaRepository expenseRepository;

    @Override
    public BigDecimal getTotalIncome(Long userId, int year, int month) {
        return incomeRepository.getTotalByUserAndMonth(userId, year, month);
    }

    @Override
    public BigDecimal getTotalExpense(Long userId, int year, int month) {
        return expenseRepository.getTotalByUserAndMonth(userId, year, month);
    }

    @Override
    public List<CategoryExpense> getExpensesByCategory(Long userId, int year, int month) {
        return expenseRepository.findExpensesGroupedByCategory(userId, year, month)
                .stream()
                .map(row -> CategoryExpense.builder()
                        .categoryId((Long) row[0])
                        .categoryName((String) row[1])
                        .totalAmount((BigDecimal) row[2])
                        .build())
                .toList();
    }
}
