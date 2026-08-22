package com.codems.fleettrack.domain.driver.mapper;

import com.codems.fleettrack.domain.driver.dto.CreateDriverRequest;
import com.codems.fleettrack.domain.driver.dto.DriverResponse;
import com.codems.fleettrack.domain.driver.dto.UpdateDriverRequest;
import com.codems.fleettrack.domain.driver.entity.Driver;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface DriverMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Driver toEntity(CreateDriverRequest request);

    DriverResponse toResponse(Driver driver);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void update(UpdateDriverRequest request, @MappingTarget Driver driver);
}
