package com.codems.policygate.domain.user.mapper;

import com.codems.policygate.domain.user.dto.UserResponse;
import com.codems.policygate.domain.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    UserResponse toResponse(User user);
}
