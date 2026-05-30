package com.udea.reportservice.infrastructure.entrypoint.rest.controller;

import com.udea.reportservice.domain.exception.DomainConstants;
import com.udea.reportservice.domain.model.ComparisonReport;
import com.udea.reportservice.domain.model.MonthlyReport;
import com.udea.reportservice.domain.usecase.ExpenseReportUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Reportes de hábitos de gasto")
@SecurityRequirement(name = "bearerAuth")
public class ReportController {

    private final ExpenseReportUseCase expenseReportUseCase;

    @GetMapping("/monthly")
    @Operation(summary = "Reporte mensual de distribución de gastos por categoría")
    public ResponseEntity<?> getMonthlyReport(@RequestParam int year,
                                              @RequestParam int month,
                                              Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        MonthlyReport report = expenseReportUseCase.getMonthlyReport(userId, year, month);

        if (report.getDistribution().isEmpty()) {
            return ResponseEntity.ok(Map.of(
                    "message", DomainConstants.NO_DATA_AVAILABLE,
                    "suggestion", DomainConstants.SUGGESTION_REGISTER
            ));
        }

        return ResponseEntity.ok(report);
    }

    @GetMapping("/comparison")
    @Operation(summary = "Comparación de hábitos de gasto entre dos meses")
    public ResponseEntity<ComparisonReport> compareMonths(@RequestParam int year1,
                                                          @RequestParam int month1,
                                                          @RequestParam int year2,
                                                          @RequestParam int month2,
                                                          Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        ComparisonReport report = expenseReportUseCase.compareMonths(userId, year1, month1, year2, month2);
        return ResponseEntity.ok(report);
    }
}
