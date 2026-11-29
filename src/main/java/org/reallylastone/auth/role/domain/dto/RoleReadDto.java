package org.reallylastone.auth.role.domain.dto;

import java.util.List;

import org.reallylastone.auth.permission.domain.dto.SimplePermissionReadDto;

public record RoleReadDto(Long id, String name, Long version,
        List<SimplePermissionReadDto> permissions) {
}
