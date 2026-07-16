package com.codems.policygate.domain.permission.controller;

import com.codems.policygate.common.constants.ApplicationConstants;
import com.codems.policygate.domain.base.BaseResponse;
import com.codems.policygate.domain.base.PageResponse;
import com.codems.policygate.domain.permission.audit.dto.PermissionChangeLogResponse;
import com.codems.policygate.domain.permission.audit.service.PermissionChangeLogService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/permission-change-logs")
@RequiredArgsConstructor
public class PermissionChangeLogController {

    private final PermissionChangeLogService changeLogService;

    @GetMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(
            summary = "List permission change logs",
            description = "Returns a paginated history of permission changes, including permission creation, "
                    + "updates, role assignments, and removals. The newest changes are returned first by default."
    )
    public ResponseEntity<BaseResponse<PageResponse<PermissionChangeLogResponse>>> list(
            @ParameterObject
            @PageableDefault(size = 20, sort = {"changedAt", "id"}, direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(BaseResponse.success(changeLogService.list(pageable)));
    }
}
