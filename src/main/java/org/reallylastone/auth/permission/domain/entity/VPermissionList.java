package org.reallylastone.auth.permission.domain.entity;

import static org.reallylastone.common.utils.Constants.AUTH_SCHEMA;

import org.hibernate.annotations.Immutable;
import org.reallylastone.common.model.ViewEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "v_permission_list", schema = AUTH_SCHEMA)
@Getter
@Setter
@Immutable
public class VPermissionList implements ViewEntity {
    @Id
    private Long permissionId;

    private String name;
}
