package com.codems.policygate.domain.permission.audit.service;

import com.codems.policygate.common.security.config.SecurityExpressions;
import com.codems.policygate.domain.base.PageResponse;
import com.codems.policygate.domain.permission.audit.repository.PermissionChangeLogRepository;
import com.codems.policygate.domain.permission.audit.dto.PermissionChangeLogResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PermissionChangeLogService {

    private final PermissionChangeLogRepository changeLogRepository;

    @PreAuthorize(SecurityExpressions.HAS_AUDIT_LOG_READ)
    public PageResponse<PermissionChangeLogResponse> list(Pageable pageable) {
        return PageResponse.from(changeLogRepository.findAll(pageable).map(PermissionChangeLogResponse::from));
    }
}
