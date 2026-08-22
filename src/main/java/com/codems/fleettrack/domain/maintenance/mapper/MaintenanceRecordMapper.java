package com.codems.fleettrack.domain.maintenance.mapper;

import com.codems.fleettrack.domain.maintenance.dto.CreateMaintenanceRecordRequest;
import com.codems.fleettrack.domain.maintenance.dto.MaintenanceRecordResponse;
import com.codems.fleettrack.domain.maintenance.dto.UpdateMaintenanceRecordRequest;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceRecord;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface MaintenanceRecordMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    MaintenanceRecord toEntity(CreateMaintenanceRecordRequest request);

    MaintenanceRecordResponse toResponse(MaintenanceRecord record);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void update(UpdateMaintenanceRecordRequest request, @MappingTarget MaintenanceRecord record);
}
