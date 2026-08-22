package com.codems.fleettrack.domain.vehicle.repository;

import com.codems.fleettrack.domain.vehicle.entity.Vehicle;
import com.codems.fleettrack.domain.vehicle.entity.VehicleStatus;
import org.springframework.data.jpa.domain.Specification;

public final class VehicleSpecifications {

    private VehicleSpecifications() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static Specification<Vehicle> withFilters(
            VehicleStatus status,
            Integer modelYear,
            Long assignedDriverId,
            String make,
            String model
    ) {
        return Specification.allOf(
                hasStatus(status),
                hasModelYear(modelYear),
                hasAssignedDriver(assignedDriverId),
                makeContains(make),
                modelContains(model)
        );
    }

    public static Specification<Vehicle> hasStatus(VehicleStatus status) {
        return (root, query, builder) -> status == null
                ? null
                : builder.equal(root.get("status"), status);
    }

    public static Specification<Vehicle> hasModelYear(Integer modelYear) {
        return (root, query, builder) -> modelYear == null
                ? null
                : builder.equal(root.get("modelYear"), modelYear);
    }

    public static Specification<Vehicle> hasAssignedDriver(Long assignedDriverId) {
        return (root, query, builder) -> assignedDriverId == null
                ? null
                : builder.equal(root.get("assignedDriverId"), assignedDriverId);
    }

    public static Specification<Vehicle> makeContains(String make) {
        return (root, query, builder) -> make == null || make.isBlank()
                ? null
                : builder.like(root.get("make"), "%" + make + "%");
    }

    public static Specification<Vehicle> modelContains(String model) {
        return (root, query, builder) -> model == null || model.isBlank()
                ? null
                : builder.like(root.get("model"), "%" + model + "%");
    }
}
