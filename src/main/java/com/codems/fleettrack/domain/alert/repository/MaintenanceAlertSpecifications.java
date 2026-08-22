package com.codems.fleettrack.domain.alert.repository;

import com.codems.fleettrack.domain.alert.entity.MaintenanceAlert;
import com.codems.fleettrack.domain.alert.entity.MaintenanceAlertType;
import org.springframework.data.jpa.domain.Specification;

public final class MaintenanceAlertSpecifications {

    private MaintenanceAlertSpecifications() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static Specification<MaintenanceAlert> withFilters(
            Long vehicleId,
            MaintenanceAlertType alertType,
            Boolean acknowledged
    ) {
        return Specification.allOf(
                hasVehicle(vehicleId),
                hasType(alertType),
                isAcknowledged(acknowledged)
        );
    }

    public static Specification<MaintenanceAlert> hasVehicle(Long vehicleId) {
        return (root, query, builder) -> vehicleId == null
                ? null
                : builder.equal(root.get("vehicleId"), vehicleId);
    }

    public static Specification<MaintenanceAlert> hasType(MaintenanceAlertType alertType) {
        return (root, query, builder) -> alertType == null
                ? null
                : builder.equal(root.get("alertType"), alertType);
    }

    public static Specification<MaintenanceAlert> isAcknowledged(Boolean acknowledged) {
        return (root, query, builder) -> acknowledged == null
                ? null
                : builder.equal(root.get("acknowledged"), acknowledged);
    }
}
