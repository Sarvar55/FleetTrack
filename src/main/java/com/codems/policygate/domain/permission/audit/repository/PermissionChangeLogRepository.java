package com.codems.policygate.domain.permission.audit.repository;

import com.codems.policygate.domain.permission.audit.entity.PermissionChangeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PermissionChangeLogRepository extends JpaRepository<PermissionChangeLog, Long> {
}
