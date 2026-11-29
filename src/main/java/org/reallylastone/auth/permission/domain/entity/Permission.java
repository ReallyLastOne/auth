package org.reallylastone.auth.permission.domain.entity;

import static org.reallylastone.common.utils.Constants.AUTH_SCHEMA;

import org.reallylastone.common.model.HasId;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "permissions", schema = AUTH_SCHEMA)
public class Permission implements HasId {

    @Id
    @Column(name = "permission_id")
    private Long permissionId;

    @Column(name = "resource_id", nullable = false)
    private Long resourceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resource_id", insertable = false, updatable = false)
    private Resource resource;

    @Column(name = "action_id", nullable = false)
    private Long actionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_id", insertable = false, updatable = false)
    private Action action;

    @Column(name = "scope_id", nullable = false)
    private Long scopeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scope_id", insertable = false, updatable = false)
    private Scope scope;

    @Override
    public Long getId() {
        return permissionId;
    }
}
