package com.tricol.inventory_management.mapper;

import com.tricol.inventory_management.dto.response.ExitSlipItemResponseDTO;
import com.tricol.inventory_management.model.ExitSlipItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ProductMapper.class})
public interface ExitSlipItemMapper {
    ExitSlipItemResponseDTO toDTO(ExitSlipItem exitSlipItem);
}
