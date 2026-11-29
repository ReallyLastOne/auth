package org.reallylastone.auth.role.domain.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RoleCreateDto(@NotBlank @Size(max = 255) String name,
        @NotNull Set<@NotNull Long> permissionIds) {
    public RoleCreateDto {
        name = name == null ? null : name.strip();
    }
}
