package com.codems.fleettrack.domain.alert.mapper;

import com.codems.fleettrack.domain.alert.dto.MaintenanceAlertResponse;
import com.codems.fleettrack.domain.alert.entity.MaintenanceAlert;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MaintenanceAlertMapper {

    MaintenanceAlertResponse toResponse(MaintenanceAlert alert);
}
