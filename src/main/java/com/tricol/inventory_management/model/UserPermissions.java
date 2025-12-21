package com.tricol.inventory_management.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "user_permissions")
@Data
public class UserPermissions {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id" , nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "permission_id")
    private Permission permission;

    @Column(name = "is_enabled")
    private boolean isEnabled;
}
