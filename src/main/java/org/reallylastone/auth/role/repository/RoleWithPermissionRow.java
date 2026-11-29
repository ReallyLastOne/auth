package org.reallylastone.auth.role.repository;

public record RoleWithPermissionRow(Long roleId, String name, Long version, Long permissionId,
        String permissionName) {
}
