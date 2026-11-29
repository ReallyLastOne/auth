package org.reallylastone.auth.role.domain.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RoleUpdateDto(@NotBlank @Size(max = 255) String name, @NotNull Long version,
        @NotNull Set<@NotNull Long> permissionIds) {
    public RoleUpdateDto {
        name = name == null ? null : name.strip();
    }
}
