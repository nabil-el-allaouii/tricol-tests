package com.tricol.inventory_management.dto.response;

import com.tricol.inventory_management.enums.ExitReason;
import com.tricol.inventory_management.enums.ExitSlipStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExitSlipResponseDTO {
    private Long id;
    private String slipNumber;
    private LocalDate exitDate;
    private String workshop;
    private ExitReason reason;
    private ExitSlipStatus status;
    private String notes;
    private List<ExitSlipItemResponseDTO> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
