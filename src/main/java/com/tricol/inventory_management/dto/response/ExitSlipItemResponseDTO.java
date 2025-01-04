package com.tricol.inventory_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExitSlipItemResponseDTO {
    private Long id;
    private ProductResponseDTO product;
    private Integer quantity;
}
