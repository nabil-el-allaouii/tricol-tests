package com.tricol.inventory_management.mapper;

import com.tricol.inventory_management.dto.response.ExitSlipResponseDTO;
import com.tricol.inventory_management.model.ExitSlip;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ExitSlipItemMapper.class})
public interface ExitSlipMapper {
    ExitSlipResponseDTO toDTO(ExitSlip exitSlip);
}
