package org.reallylastone.auth.permission.domain.entity;

import static org.reallylastone.common.utils.Constants.AUTH_SCHEMA;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "scopes", schema = AUTH_SCHEMA)
public class Scope {

    @Id
    @Column(name = "scope_id")
    private Long scopeId;

    @Column(name = "name", nullable = false)
    private String name;
}
