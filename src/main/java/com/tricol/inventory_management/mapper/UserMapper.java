package com.tricol.inventory_management.mapper;

import com.tricol.inventory_management.dto.request.create.UserRequest;
import com.tricol.inventory_management.dto.response.UserResponse;
import com.tricol.inventory_management.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "role.name" , target = "role")
    UserResponse toResponse(User user);

    void updateEntity(UserRequest request , @MappingTarget User user);
}
