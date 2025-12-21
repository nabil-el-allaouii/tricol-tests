package com.tricol.inventory_management.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table
@Data
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

}
