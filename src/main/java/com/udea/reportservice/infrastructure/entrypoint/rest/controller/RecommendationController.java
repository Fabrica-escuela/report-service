package com.udea.reportservice.infrastructure.entrypoint.rest.controller;

import com.udea.reportservice.domain.model.Recommendation;
import com.udea.reportservice.domain.usecase.RecommendationUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
@Tag(name = "Recommendations", description = "Recomendaciones financieras basadas en hábitos de gasto")
@SecurityRequirement(name = "bearerAuth")
public class RecommendationController {

    private final RecommendationUseCase recommendationUseCase;

    @GetMapping
    @Operation(summary = "Obtener recomendaciones financieras del mes")
    public ResponseEntity<List<Recommendation>> getRecommendations(@RequestParam int year,
                                                                    @RequestParam int month,
                                                                    Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        List<Recommendation> recommendations = recommendationUseCase.getRecommendations(userId, year, month);
        return ResponseEntity.ok(recommendations);
    }
}
