package org.reallylastone.auth.role.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.reallylastone.auth.role.repository.RoleWithPermissionRow;

class RoleMapperTest {

    private final RoleMapper mapper = Mappers.getMapper(RoleMapper.class);

    @Test
    void toReadDto_collectsOneEntryPerAssignedPermission() {
        var rows = List.of(new RoleWithPermissionRow(1L, "admin", 3L, 10L, "roles:read:all"),
                new RoleWithPermissionRow(1L, "admin", 3L, 11L, "roles:modify:all"));

        var result = mapper.toReadDto(rows);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("admin");
        assertThat(result.version()).isEqualTo(3L);
        assertThat(result.permissions()).extracting("id", "name")
                .containsExactly(tuple(10L, "roles:read:all"), tuple(11L, "roles:modify:all"));
    }

    @Test
    void toReadDto_returnsEmptyPermissions_whenRoleHasNoAssignedPermissions() {
        var rows = List.of(new RoleWithPermissionRow(1L, "admin", 0L, null, null));

        var result = mapper.toReadDto(rows);

        assertThat(result.permissions()).isEmpty();
    }
}
