package com.codems.policygate.domain.role.mapper;

import com.codems.policygate.domain.role.dto.RoleResponse;
import com.codems.policygate.domain.role.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RoleMapper {

    RoleResponse toResponse(Role role);
}
