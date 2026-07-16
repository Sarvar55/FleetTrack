package com.codems.policygate.domain.permission.audit.service;

import com.codems.policygate.domain.permission.audit.entity.PermissionChangeAction;
import com.codems.policygate.domain.permission.audit.entity.PermissionChangeLog;
import com.codems.policygate.domain.permission.audit.repository.PermissionChangeLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PermissionAuditService {

    private final PermissionChangeLogRepository changeLogRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(PermissionChangeAction action, Long permissionId, Long roleId) {
        changeLogRepository.save(PermissionChangeLog.of(action, permissionId, roleId));
    }
}
