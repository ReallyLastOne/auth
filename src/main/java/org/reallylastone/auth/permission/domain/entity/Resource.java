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
@Table(name = "resources", schema = AUTH_SCHEMA)
public class Resource {

    @Id
    @Column(name = "resource_id")
    private Long resourceId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "owner_module_id")
    private Long ownerModuleId;

    @Column(name = "description", nullable = false)
    private String description;
}
