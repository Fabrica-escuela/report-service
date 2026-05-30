package com.udea.reportservice.infrastructure.driven.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "categories")
@Getter
public class CategoryEntity {

    @Id
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    private String name;

    private String type;
}
