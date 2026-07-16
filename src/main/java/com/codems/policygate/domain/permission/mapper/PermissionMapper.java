package com.codems.policygate.domain.permission.mapper;

import com.codems.policygate.domain.permission.dto.PermissionResponse;
import com.codems.policygate.domain.permission.entity.Permission;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PermissionMapper {

    PermissionResponse toResponse(Permission permission);
}
