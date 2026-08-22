package com.codems.fleettrack.domain.location.mapper;

import com.codems.fleettrack.domain.location.dto.LocationUpdateRequest;
import com.codems.fleettrack.domain.location.dto.VehicleLocationResponse;
import com.codems.fleettrack.domain.location.entity.VehicleLocation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VehicleLocationMapper {

    @Mapping(target = "id", ignore = true)
    VehicleLocation toEntity(LocationUpdateRequest request);

    VehicleLocationResponse toResponse(VehicleLocation location);
}
