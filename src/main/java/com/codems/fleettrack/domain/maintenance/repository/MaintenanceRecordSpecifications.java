package com.codems.fleettrack.domain.maintenance.repository;

import com.codems.fleettrack.domain.maintenance.entity.MaintenanceRecord;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceStatus;
import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

public final class MaintenanceRecordSpecifications {

    private MaintenanceRecordSpecifications() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static Specification<MaintenanceRecord> withFilters(
            Long vehicleId,
            MaintenanceStatus status,
            String serviceType,
            LocalDate serviceDateFrom,
            LocalDate serviceDateTo,
            LocalDate nextServiceDueBefore
    ) {
        return Specification.allOf(
                hasVehicle(vehicleId),
                hasStatus(status),
                serviceTypeContains(serviceType),
                serviceDateOnOrAfter(serviceDateFrom),
                serviceDateOnOrBefore(serviceDateTo),
                nextServiceDueOnOrBefore(nextServiceDueBefore)
        );
    }

    public static Specification<MaintenanceRecord> hasVehicle(Long vehicleId) {
        return (root, query, builder) -> vehicleId == null
                ? null
                : builder.equal(root.get("vehicleId"), vehicleId);
    }

    public static Specification<MaintenanceRecord> hasStatus(MaintenanceStatus status) {
        return (root, query, builder) -> status == null
                ? null
                : builder.equal(root.get("status"), status);
    }

    public static Specification<MaintenanceRecord> serviceTypeContains(String serviceType) {
        return (root, query, builder) -> serviceType == null || serviceType.isBlank()
                ? null
                : builder.like(root.get("serviceType"), "%" + serviceType + "%");
    }

    public static Specification<MaintenanceRecord> serviceDateOnOrAfter(LocalDate date) {
        return (root, query, builder) -> date == null
                ? null
                : builder.greaterThanOrEqualTo(root.get("serviceDate"), date);
    }

    public static Specification<MaintenanceRecord> serviceDateOnOrBefore(LocalDate date) {
        return (root, query, builder) -> date == null
                ? null
                : builder.lessThanOrEqualTo(root.get("serviceDate"), date);
    }

    public static Specification<MaintenanceRecord> nextServiceDueOnOrBefore(LocalDate date) {
        return (root, query, builder) -> date == null
                ? null
                : builder.lessThanOrEqualTo(root.get("nextServiceDate"), date);
    }
}
