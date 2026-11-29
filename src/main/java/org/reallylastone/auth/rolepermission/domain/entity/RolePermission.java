package org.reallylastone.auth.rolepermission.domain.entity;

import static org.reallylastone.common.utils.Constants.AUTH_SCHEMA;

import org.reallylastone.auth.permission.domain.entity.Permission;
import org.reallylastone.auth.role.domain.entity.Role;
import org.reallylastone.common.model.AuditableEntity;
import org.reallylastone.common.model.HasId;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "role_permissions", schema = AUTH_SCHEMA)
@Getter
@Setter
public class RolePermission extends AuditableEntity implements HasId {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "role_permission_seq")
    @SequenceGenerator(name = "role_permission_seq", sequenceName = "role_permission_id_seq",
            allocationSize = 1)
    @Column(name = "role_permission_id")
    private Long rolePermissionId;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", insertable = false, updatable = false)
    private Role role;

    @Column(name = "permission_id", nullable = false)
    private Long permissionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "permission_id", insertable = false, updatable = false)
    private Permission permission;

    @Override
    public Long getId() {
        return rolePermissionId;
    }
}
