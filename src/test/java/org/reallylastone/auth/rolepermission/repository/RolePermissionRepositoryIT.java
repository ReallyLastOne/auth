package org.reallylastone.auth.rolepermission.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.reallylastone.auth.AuthApplication;
import org.reallylastone.auth.permission.domain.entity.Action;
import org.reallylastone.auth.permission.domain.entity.Permission;
import org.reallylastone.auth.permission.domain.entity.Resource;
import org.reallylastone.auth.permission.domain.entity.Scope;
import org.reallylastone.auth.permission.repository.PermissionRepository;
import org.reallylastone.auth.role.domain.entity.Role;
import org.reallylastone.auth.role.repository.RoleRepository;
import org.reallylastone.auth.rolepermission.domain.entity.RolePermission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@ContextConfiguration(classes = AuthApplication.class)
class RolePermissionRepositoryIT {

    @Autowired
    private RolePermissionRepository repository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private PermissionRepository permissionRepository;
    @Autowired
    private TestEntityManager entityManager;

    private Long role() {
        Role role = new Role();
        role.setName("admin");
        role.setSystem(false);
        role.setCreatedBy("TEST");
        role.setCreatedAt(Instant.now());
        return roleRepository.save(role).getRoleId();
    }

    private Long permission(Long id) {
        Resource resource = new Resource();
        resource.setResourceId(id);
        resource.setName("resource-" + id);
        resource.setDescription("Resource " + id);
        entityManager.persist(resource);

        Action action = new Action();
        action.setActionId(id);
        action.setName("action-" + id);
        entityManager.persist(action);

        Scope scope = new Scope();
        scope.setScopeId(id);
        scope.setName("scope-" + id);
        entityManager.persist(scope);

        Permission permission = new Permission();
        permission.setPermissionId(id);
        permission.setResourceId(id);
        permission.setActionId(id);
        permission.setScopeId(id);
        permissionRepository.save(permission);

        return id;
    }

    private RolePermission rolePermission(Long roleId, Long permissionId, boolean deleted) {
        RolePermission rolePermission = new RolePermission();
        rolePermission.setRoleId(roleId);
        rolePermission.setPermissionId(permissionId);
        rolePermission.setDeleted(deleted);
        rolePermission.setCreatedBy("TEST");
        rolePermission.setCreatedAt(Instant.now());
        return repository.save(rolePermission);
    }

    @Test
    void deleteByRoleId_softDeletesActiveAssignments() {
        Long roleId = role();
        Long permissionId = permission(10L);
        RolePermission assignment = rolePermission(roleId, permissionId, false);

        repository.deleteByRoleId(roleId, "TEST", Instant.now());

        var updated = repository.findById(assignment.getRolePermissionId()).orElseThrow();
        assertThat(updated.isDeleted()).isTrue();
    }
}
