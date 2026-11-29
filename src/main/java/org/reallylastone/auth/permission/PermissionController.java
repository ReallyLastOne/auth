package org.reallylastone.auth.permission;

import static org.reallylastone.common.utils.Constants.AUTH_API_PREFIX;

import org.reallylastone.auth.permission.domain.entity.VPermissionList;
import org.reallylastone.auth.permission.service.PermissionService;
import org.reallylastone.auth.utils.Permissions;
import org.reallylastone.common.page.model.DataPage;
import org.reallylastone.common.page.query.QueryPageRequest;
import org.reallylastone.common.page.query.QueryRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(AUTH_API_PREFIX + "/permissions")
@Tag(name = "Permissions")
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping
    @Operation(summary = "Returns a paginated list of available permissions")
    @PreAuthorize("hasAuthority('" + Permissions.ROLES_READ_ALL + "')")
    public DataPage<VPermissionList> getPermissions(@QueryRequest @Valid QueryPageRequest request) {
        return permissionService.find(request);
    }
}
