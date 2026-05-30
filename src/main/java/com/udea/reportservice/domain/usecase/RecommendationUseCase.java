package com.udea.reportservice.domain.usecase;

import com.udea.reportservice.domain.exception.DomainConstants;
import com.udea.reportservice.domain.exception.InvalidPeriodException;
import com.udea.reportservice.domain.gateway.FinancialDataGateway;
import com.udea.reportservice.domain.model.CategoryExpense;
import com.udea.reportservice.domain.model.Recommendation;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@RequiredArgsConstructor
public class RecommendationUseCase {

    private static final BigDecimal CATEGORY_THRESHOLD = BigDecimal.valueOf(30);
    private static final BigDecimal SAVINGS_HEALTHY_THRESHOLD = BigDecimal.valueOf(20);
    private static final int CONSECUTIVE_MONTHS_REQUIRED = 2;

    private final FinancialDataGateway financialDataGateway;

    public List<Recommendation> getRecommendations(Long userId, int year, int month) {
        validatePeriod(year, month);

        BigDecimal totalIncome = financialDataGateway.getTotalIncome(userId, year, month);
        BigDecimal totalExpense = financialDataGateway.getTotalExpense(userId, year, month);
        List<CategoryExpense> expensesByCategory = financialDataGateway.getExpensesByCategory(userId, year, month);

        List<Recommendation> recommendations = new ArrayList<>();

        if (totalIncome.compareTo(BigDecimal.ZERO) == 0 && totalExpense.compareTo(BigDecimal.ZERO) == 0) {
            return recommendations;
        }

        checkCategoryOverspending(recommendations, expensesByCategory, totalIncome);
        checkNoSavings(recommendations, totalIncome, totalExpense, expensesByCategory);
        checkHealthySavings(recommendations, userId, year, month);

        return recommendations;
    }

    private void checkCategoryOverspending(List<Recommendation> recommendations,
                                           List<CategoryExpense> expenses,
                                           BigDecimal totalIncome) {
        if (totalIncome.compareTo(BigDecimal.ZERO) <= 0) return;

        for (CategoryExpense expense : expenses) {
            BigDecimal percentage = expense.getTotalAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(totalIncome, 2, RoundingMode.HALF_UP);

            if (percentage.compareTo(CATEGORY_THRESHOLD) > 0) {
                recommendations.add(Recommendation.builder()
                        .type("CATEGORY_OVERSPENDING")
                        .message("Considera reducir gastos en " + expense.getCategoryName() + " para mejorar tu ahorro")
                        .category(expense.getCategoryName())
                        .currentPercentage(percentage + "%")
                        .recommendedPercentage("30% o menos")
                        .build());
            }
        }
    }

    private void checkNoSavings(List<Recommendation> recommendations,
                                BigDecimal totalIncome,
                                BigDecimal totalExpense,
                                List<CategoryExpense> expensesByCategory) {
        BigDecimal balance = totalIncome.subtract(totalExpense);

        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            String topCategory = expensesByCategory.stream()
                    .max(Comparator.comparing(CategoryExpense::getTotalAmount))
                    .map(CategoryExpense::getCategoryName)
                    .orElse("gastos variables");

            recommendations.add(Recommendation.builder()
                    .type("NO_SAVINGS")
                    .message("No estás ahorrando este mes, intenta reducir gastos variables")
                    .category(topCategory)
                    .suggestions(List.of("Reduce gastos en " + topCategory))
                    .build());
        }
    }

    private void checkHealthySavings(List<Recommendation> recommendations,
                                     Long userId, int year, int month) {
        boolean consecutiveSavings = true;

        for (int i = 0; i < CONSECUTIVE_MONTHS_REQUIRED; i++) {
            YearMonth ym = YearMonth.of(year, month).minusMonths(i);
            BigDecimal income = financialDataGateway.getTotalIncome(userId, ym.getYear(), ym.getMonthValue());
            BigDecimal expense = financialDataGateway.getTotalExpense(userId, ym.getYear(), ym.getMonthValue());

            if (income.compareTo(BigDecimal.ZERO) <= 0) {
                consecutiveSavings = false;
                break;
            }

            BigDecimal savingsRate = income.subtract(expense)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(income, 2, RoundingMode.HALF_UP);

            if (savingsRate.compareTo(SAVINGS_HEALTHY_THRESHOLD) < 0) {
                consecutiveSavings = false;
                break;
            }
        }

        if (consecutiveSavings) {
            recommendations.add(Recommendation.builder()
                    .type("HEALTHY_SAVINGS")
                    .message("Excelentes hábitos, considera invertir tu excedente de ahorro")
                    .suggestions(List.of(
                            "CDT (Certificado de Depósito a Término) - Riesgo bajo",
                            "Fondos de inversión colectiva - Riesgo medio",
                            "Acciones o ETFs - Riesgo alto"
                    ))
                    .build());
        }
    }

    private void validatePeriod(int year, int month) {
        if (month < DomainConstants.MIN_MONTH || month > DomainConstants.MAX_MONTH) {
            throw new InvalidPeriodException(DomainConstants.INVALID_MONTH);
        }
        int currentYear = java.time.Year.now().getValue();
        if (year < DomainConstants.MIN_YEAR || year > currentYear) {
            throw new InvalidPeriodException(DomainConstants.INVALID_YEAR);
        }
        if (YearMonth.of(year, month).isAfter(YearMonth.now())) {
            throw new InvalidPeriodException(DomainConstants.FUTURE_PERIOD);
        }
    }
}
