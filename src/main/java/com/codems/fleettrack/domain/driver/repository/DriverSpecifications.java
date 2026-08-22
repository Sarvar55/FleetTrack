package com.codems.fleettrack.domain.driver.repository;

import com.codems.fleettrack.domain.driver.entity.Driver;
import com.codems.fleettrack.domain.driver.entity.DriverStatus;
import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

public final class DriverSpecifications {

    private DriverSpecifications() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static Specification<Driver> withFilters(
            DriverStatus status,
            LocalDate licenseExpiresBefore,
            LocalDate licenseExpiresAfter,
            String search
    ) {
        return Specification.allOf(
                hasStatus(status),
                licenseExpiresOnOrBefore(licenseExpiresBefore),
                licenseExpiresOnOrAfter(licenseExpiresAfter),
                searchContains(search)
        );
    }

    public static Specification<Driver> hasStatus(DriverStatus status) {
        return (root, query, builder) -> status == null
                ? null
                : builder.equal(root.get("status"), status);
    }

    public static Specification<Driver> licenseExpiresOnOrBefore(LocalDate date) {
        return (root, query, builder) -> date == null
                ? null
                : builder.lessThanOrEqualTo(root.get("licenseExpiryDate"), date);
    }

    public static Specification<Driver> licenseExpiresOnOrAfter(LocalDate date) {
        return (root, query, builder) -> date == null
                ? null
                : builder.greaterThanOrEqualTo(root.get("licenseExpiryDate"), date);
    }

    public static Specification<Driver> searchContains(String search) {
        return (root, query, builder) -> search == null || search.isBlank()
                ? null
                : builder.or(
                        builder.like(root.get("firstName"), "%" + search + "%"),
                        builder.like(root.get("lastName"), "%" + search + "%"),
                        builder.like(root.get("email"), "%" + search + "%"),
                        builder.like(root.get("licenseNumber"), "%" + search + "%")
                );
    }
}
