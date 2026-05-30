package com.udea.reportservice.infrastructure.driven.persistence.repository;

import com.udea.reportservice.infrastructure.driven.persistence.entity.ExpenseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ExpenseReportJpaRepository extends JpaRepository<ExpenseEntity, Long> {

    @Query("""
        SELECT e.category.id, e.category.name, SUM(e.amount)
        FROM ExpenseEntity e
        WHERE e.userId = :userId
          AND YEAR(e.date) = :year
          AND MONTH(e.date) = :month
        GROUP BY e.category.id, e.category.name
    """)
    List<Object[]> findExpensesGroupedByCategory(@Param("userId") Long userId,
                                                  @Param("year") int year,
                                                  @Param("month") int month);

    @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM ExpenseEntity e
        WHERE e.userId = :userId
          AND YEAR(e.date) = :year
          AND MONTH(e.date) = :month
    """)
    BigDecimal getTotalByUserAndMonth(@Param("userId") Long userId,
                                      @Param("year") int year,
                                      @Param("month") int month);
}
