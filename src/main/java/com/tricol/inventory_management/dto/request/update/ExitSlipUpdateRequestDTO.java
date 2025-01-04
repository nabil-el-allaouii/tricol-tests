package com.tricol.inventory_management.dto.request.update;

import com.tricol.inventory_management.dto.request.create.ExitSlipItemRequestDTO;
import com.tricol.inventory_management.enums.ExitReason;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExitSlipUpdateRequestDTO {
    @NotNull(message = "Exit date is required")
    private LocalDate exitDate;

    @NotBlank(message = "Workshop is required")
    @Size(max = 255, message = "Workshop must not exceed 255 characters")
    private String workshop;

    @NotNull(message = "Reason is required")
    private ExitReason reason;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;

    @NotEmpty(message = "At least one item is required")
    @Valid
    private List<ExitSlipItemRequestDTO> items;
}
