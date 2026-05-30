package com.udea.reportservice.application.config;

import com.udea.reportservice.domain.gateway.ExpenseReportGateway;
import com.udea.reportservice.domain.gateway.FinancialDataGateway;
import com.udea.reportservice.domain.usecase.ExpenseReportUseCase;
import com.udea.reportservice.domain.usecase.RecommendationUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ReportBeanConfig {

    @Bean
    public ExpenseReportUseCase expenseReportUseCase(ExpenseReportGateway expenseReportGateway) {
        return new ExpenseReportUseCase(expenseReportGateway);
    }

    @Bean
    public RecommendationUseCase recommendationUseCase(FinancialDataGateway financialDataGateway) {
        return new RecommendationUseCase(financialDataGateway);
    }
}
