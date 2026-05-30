package com.udea.reportservice.infrastructure.driven.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "expenses")
@Getter
public class ExpenseEntity {

    @Id
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    private BigDecimal amount;

    private LocalDate date;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private CategoryEntity category;
}
