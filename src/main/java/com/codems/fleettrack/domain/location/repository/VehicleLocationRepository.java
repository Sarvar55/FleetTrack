package com.codems.fleettrack.domain.location.repository;

import com.codems.fleettrack.domain.location.entity.VehicleLocation;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleLocationRepository extends JpaRepository<VehicleLocation, Long> {

    Optional<VehicleLocation> findFirstByVehicleIdOrderByRecordedAtDesc(Long vehicleId);

    Page<VehicleLocation> findByVehicleId(Long vehicleId, Pageable pageable);
}
