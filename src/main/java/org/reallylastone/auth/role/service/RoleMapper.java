package org.reallylastone.auth.role.service;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.reallylastone.auth.permission.domain.dto.SimplePermissionReadDto;
import org.reallylastone.auth.role.domain.dto.RoleCreateDto;
import org.reallylastone.auth.role.domain.dto.RoleReadDto;
import org.reallylastone.auth.role.domain.dto.RoleUpdateDto;
import org.reallylastone.auth.role.domain.entity.Role;
import org.reallylastone.auth.role.repository.RoleWithPermissionRow;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    Role toEntity(@MappingTarget Role role, RoleUpdateDto dto);

    Role toEntity(@MappingTarget Role role, RoleCreateDto dto);

    default RoleReadDto toReadDto(List<RoleWithPermissionRow> rows) {
        var permissions = rows.stream().filter(row -> row.permissionId() != null)
                .map(row -> new SimplePermissionReadDto(row.permissionId(), row.permissionName()))
                .toList();

        var first = rows.getFirst();
        return new RoleReadDto(first.roleId(), first.name(), first.version(), permissions);
    }
}
