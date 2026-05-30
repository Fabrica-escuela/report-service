package com.udea.reportservice.infrastructure.driven.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "incomes")
@Getter
public class IncomeEntity {

    @Id
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    private BigDecimal amount;

    private LocalDate date;
}
