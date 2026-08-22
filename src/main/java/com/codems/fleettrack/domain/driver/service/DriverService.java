package com.codems.fleettrack.domain.driver.service;

import com.codems.fleettrack.common.exceptions.types.BaseException;
import com.codems.fleettrack.common.exceptions.types.CommonErrorType;
import com.codems.fleettrack.common.exceptions.types.ResourceNotFoundException;
import com.codems.fleettrack.domain.base.PageResponse;
import com.codems.fleettrack.domain.driver.dto.CreateDriverRequest;
import com.codems.fleettrack.domain.driver.dto.DriverResponse;
import com.codems.fleettrack.domain.driver.dto.UpdateDriverRequest;
import com.codems.fleettrack.domain.driver.dto.DriverSummaryResponse;
import com.codems.fleettrack.domain.driver.entity.Driver;
import com.codems.fleettrack.domain.driver.entity.DriverStatus;
import com.codems.fleettrack.domain.driver.mapper.DriverMapper;
import com.codems.fleettrack.domain.driver.repository.DriverRepository;
import com.codems.fleettrack.domain.driver.repository.DriverSpecifications;
import com.codems.fleettrack.domain.driver.repository.DriverSummaryProjection;
import com.codems.fleettrack.domain.vehicle.repository.VehicleRepository;
import java.time.LocalDate;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DriverService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "firstName", "lastName", "email", "licenseNumber", "licenseExpiryDate",
            "status", "createdAt", "updatedAt"
    );
    private static final int MAX_PAGE_SIZE = 100;

    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverMapper driverMapper;

    @Transactional
    @CacheEvict(cacheNames = {"drivers", "driverSummaries"}, allEntries = true)
    public DriverResponse create(CreateDriverRequest request) {
        ensureUniqueFields(request.email(), request.licenseNumber(), null);

        Driver driver = driverMapper.toEntity(request);
        if (driver.getStatus() == null) {
            driver.setStatus(DriverStatus.ACTIVE);
        }
        return driverMapper.toResponse(driverRepository.save(driver));
    }

    @Cacheable(cacheNames = "drivers", key = "#id")
    public DriverResponse getById(Long id) {
        return driverMapper.toResponse(findById(id));
    }

    @Cacheable(cacheNames = "driverSummaries", key = "'all'")
    public DriverSummaryResponse getSummary() {
        DriverSummaryProjection summary = driverRepository.getSummary();
        return new DriverSummaryResponse(
                summary.getTotalDrivers(),
                summary.getActiveDrivers(),
                summary.getInactiveDrivers(),
                summary.getSuspendedDrivers(),
                summary.getAssignedDrivers(),
                summary.getUnassignedDrivers()
        );
    }

    public PageResponse<DriverResponse> findAll(
            DriverStatus status,
            LocalDate licenseExpiresBefore,
            LocalDate licenseExpiresAfter,
            String search,
            int page,
            int size,
            String sortBy,
            Sort.Direction direction
    ) {
        validatePageRequest(page, size, sortBy);
        if (licenseExpiresBefore != null && licenseExpiresAfter != null
                && licenseExpiresAfter.isAfter(licenseExpiresBefore)) {
            throw BaseException.of(
                    CommonErrorType.BAD_REQUEST,
                    "licenseExpiresAfter cannot be later than licenseExpiresBefore"
            );
        }

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<DriverResponse> result = driverRepository.findAll(
                DriverSpecifications.withFilters(status, licenseExpiresBefore, licenseExpiresAfter, search),
                pageRequest
        ).map(driverMapper::toResponse);
        return PageResponse.from(result);
    }

    @Transactional
    @CacheEvict(cacheNames = {"drivers", "driverSummaries"}, allEntries = true)
    public DriverResponse update(Long id, UpdateDriverRequest request) {
        Driver driver = findById(id);
        ensureUniqueFields(request.email(), request.licenseNumber(), id);

        driverMapper.update(request, driver);
        return driverMapper.toResponse(driverRepository.save(driver));
    }

    @Transactional
    @CacheEvict(cacheNames = {"drivers", "driverSummaries"}, allEntries = true)
    public void delete(Long id) {
        Driver driver = findById(id);
        if (vehicleRepository.existsByAssignedDriverId(id)) {
            throw BaseException.of(
                    CommonErrorType.CONFLICT,
                    "Driver cannot be deleted while vehicles are assigned: " + id
            );
        }
        driverRepository.delete(driver);
    }

    private Driver findById(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forResource("Driver", id));
    }

    private void ensureUniqueFields(String email, String licenseNumber, Long currentDriverId) {
        boolean emailExists = currentDriverId == null
                ? driverRepository.existsByEmail(email)
                : driverRepository.existsByEmailAndIdNot(email, currentDriverId);
        if (emailExists) {
            throw BaseException.of(CommonErrorType.CONFLICT, "Driver email already exists: " + email);
        }

        boolean licenseExists = currentDriverId == null
                ? driverRepository.existsByLicenseNumber(licenseNumber)
                : driverRepository.existsByLicenseNumberAndIdNot(licenseNumber, currentDriverId);
        if (licenseExists) {
            throw BaseException.of(CommonErrorType.CONFLICT, "License number already exists: " + licenseNumber);
        }
    }

    private void validatePageRequest(int page, int size, String sortBy) {
        if (page < 0) {
            throw BaseException.of(CommonErrorType.BAD_REQUEST, "Page must be zero or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw BaseException.of(CommonErrorType.BAD_REQUEST, "Size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw BaseException.of(CommonErrorType.BAD_REQUEST, "Unsupported sort field: " + sortBy);
        }
    }
}
