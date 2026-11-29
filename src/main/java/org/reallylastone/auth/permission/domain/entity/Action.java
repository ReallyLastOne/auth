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
@Table(name = "actions", schema = AUTH_SCHEMA)
public class Action {

    @Id
    @Column(name = "action_id")
    private Long actionId;

    @Column(name = "name", nullable = false)
    private String name;
}
