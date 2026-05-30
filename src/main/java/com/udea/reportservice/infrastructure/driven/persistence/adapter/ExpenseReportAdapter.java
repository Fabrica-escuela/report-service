package com.udea.reportservice.infrastructure.driven.persistence.adapter;

import com.udea.reportservice.domain.gateway.ExpenseReportGateway;
import com.udea.reportservice.domain.model.CategoryExpense;
import com.udea.reportservice.infrastructure.driven.persistence.repository.ExpenseReportJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ExpenseReportAdapter implements ExpenseReportGateway {

    private final ExpenseReportJpaRepository repository;

    @Override
    public List<CategoryExpense> getExpensesByCategory(Long userId, int year, int month) {
        return repository.findExpensesGroupedByCategory(userId, year, month)
                .stream()
                .map(row -> CategoryExpense.builder()
                        .categoryId((Long) row[0])
                        .categoryName((String) row[1])
                        .totalAmount((BigDecimal) row[2])
                        .build())
                .toList();
    }
}
