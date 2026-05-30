package com.udea.reportservice.domain.usecase;

import com.udea.reportservice.domain.exception.DomainConstants;
import com.udea.reportservice.domain.exception.InvalidPeriodException;
import com.udea.reportservice.domain.exception.SamePeriodException;
import com.udea.reportservice.domain.gateway.ExpenseReportGateway;
import com.udea.reportservice.domain.model.CategoryComparison;
import com.udea.reportservice.domain.model.CategoryExpense;
import com.udea.reportservice.domain.model.ComparisonReport;
import com.udea.reportservice.domain.model.MonthlyReport;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class ExpenseReportUseCase {

    private final ExpenseReportGateway expenseReportGateway;

    public MonthlyReport getMonthlyReport(Long userId, int year, int month) {
        validatePeriod(year, month);

        List<CategoryExpense> expenses = expenseReportGateway.getExpensesByCategory(userId, year, month);

        if (expenses.isEmpty()) {
            return MonthlyReport.builder()
                    .year(year)
                    .month(month)
                    .totalExpense(BigDecimal.ZERO)
                    .distribution(List.of())
                    .topCategories(List.of())
                    .build();
        }

        BigDecimal total = expenses.stream()
                .map(CategoryExpense::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        expenses.forEach(e -> e.setPercentage(
                e.getTotalAmount().multiply(BigDecimal.valueOf(100))
                        .divide(total, 2, RoundingMode.HALF_UP)
                        .doubleValue()
        ));

        List<CategoryExpense> top3 = expenses.stream()
                .sorted(Comparator.comparing(CategoryExpense::getTotalAmount).reversed())
                .limit(3)
                .toList();

        return MonthlyReport.builder()
                .year(year)
                .month(month)
                .totalExpense(total)
                .distribution(expenses)
                .topCategories(top3)
                .build();
    }

    public ComparisonReport compareMonths(Long userId, int year1, int month1, int year2, int month2) {
        validatePeriod(year1, month1);
        validatePeriod(year2, month2);

        if (year1 == year2 && month1 == month2) {
            throw new SamePeriodException(DomainConstants.SAME_PERIOD);
        }

        List<CategoryExpense> expensesMonth1 = expenseReportGateway.getExpensesByCategory(userId, year1, month1);
        List<CategoryExpense> expensesMonth2 = expenseReportGateway.getExpensesByCategory(userId, year2, month2);

        Map<Long, CategoryExpense> mapMonth1 = expensesMonth1.stream()
                .collect(Collectors.toMap(CategoryExpense::getCategoryId, e -> e));
        Map<Long, CategoryExpense> mapMonth2 = expensesMonth2.stream()
                .collect(Collectors.toMap(CategoryExpense::getCategoryId, e -> e));

        Set<Long> allCategories = new HashSet<>();
        allCategories.addAll(mapMonth1.keySet());
        allCategories.addAll(mapMonth2.keySet());

        List<CategoryComparison> comparisons = allCategories.stream()
                .map(catId -> {
                    CategoryExpense e1 = mapMonth1.get(catId);
                    CategoryExpense e2 = mapMonth2.get(catId);
                    BigDecimal amount1 = e1 != null ? e1.getTotalAmount() : BigDecimal.ZERO;
                    BigDecimal amount2 = e2 != null ? e2.getTotalAmount() : BigDecimal.ZERO;
                    BigDecimal diff = amount2.subtract(amount1);
                    String name = e2 != null ? e2.getCategoryName() : e1.getCategoryName();

                    return CategoryComparison.builder()
                            .categoryId(catId)
                            .categoryName(name)
                            .amountMonth1(amount1)
                            .amountMonth2(amount2)
                            .difference(diff)
                            .increased(diff.compareTo(BigDecimal.ZERO) > 0)
                            .build();
                })
                .sorted(Comparator.comparing(CategoryComparison::getDifference).reversed())
                .toList();

        return ComparisonReport.builder()
                .year1(year1).month1(month1)
                .year2(year2).month2(month2)
                .comparisons(comparisons)
                .build();
    }

    private void validatePeriod(int year, int month) {
        if (month < DomainConstants.MIN_MONTH || month > DomainConstants.MAX_MONTH) {
            throw new InvalidPeriodException(DomainConstants.INVALID_MONTH);
        }
        java.time.YearMonth current = java.time.YearMonth.now();
        if (year < DomainConstants.MIN_YEAR || year > current.getYear()) {
            throw new InvalidPeriodException(DomainConstants.INVALID_YEAR);
        }
        if (java.time.YearMonth.of(year, month).isAfter(current)) {
            throw new InvalidPeriodException(DomainConstants.FUTURE_PERIOD);
        }
    }
}
