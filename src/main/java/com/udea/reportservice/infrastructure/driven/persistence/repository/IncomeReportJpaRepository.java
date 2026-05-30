package com.udea.reportservice.infrastructure.driven.persistence.repository;

import com.udea.reportservice.infrastructure.driven.persistence.entity.IncomeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface IncomeReportJpaRepository extends JpaRepository<IncomeEntity, Long> {

    @Query("""
        SELECT COALESCE(SUM(i.amount), 0)
        FROM IncomeEntity i
        WHERE i.userId = :userId
          AND YEAR(i.date) = :year
          AND MONTH(i.date) = :month
    """)
    BigDecimal getTotalByUserAndMonth(@Param("userId") Long userId,
                                      @Param("year") int year,
                                      @Param("month") int month);
}
