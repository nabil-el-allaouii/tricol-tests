package com.tricol.inventory_management.model;

import com.tricol.inventory_management.enums.ExitReason;
import com.tricol.inventory_management.enums.ExitSlipStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "exit_slip")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExitSlip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slip_number", nullable = false, unique = true, length = 100)
    private String slipNumber;

    @Column(name = "exit_date", nullable = false)
    private LocalDate exitDate;

    @Column(name = "workshop", nullable = false, length = 255)
    private String workshop;

    @Enumerated(EnumType.STRING)
    @Column(name = "reason", nullable = false, length = 20)
    private ExitReason reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ExitSlipStatus status;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "exitSlip", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ExitSlipItem> items = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
