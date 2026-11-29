package org.reallylastone.auth.role.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.reallylastone.auth.AuthApplication;
import org.reallylastone.auth.permission.domain.entity.Action;
import org.reallylastone.auth.permission.domain.entity.Permission;
import org.reallylastone.auth.permission.domain.entity.Resource;
import org.reallylastone.auth.permission.domain.entity.Scope;
import org.reallylastone.auth.permission.domain.entity.VPermissionList;
import org.reallylastone.auth.permission.repository.PermissionRepository;
import org.reallylastone.auth.permission.repository.VPermissionListRepository;
import org.reallylastone.auth.role.domain.entity.Role;
import org.reallylastone.auth.rolepermission.domain.entity.RolePermission;
import org.reallylastone.auth.rolepermission.repository.RolePermissionRepository;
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
class RoleRepositoryIT {

    @Autowired
    private RoleRepository repository;
    @Autowired
    private RolePermissionRepository rolePermissionRepository;
    @Autowired
    private PermissionRepository permissionRepository;
    @Autowired
    private VPermissionListRepository permissionListRepository;
    @Autowired
    private TestEntityManager entityManager;

    private Role role(String name, boolean deleted) {
        Role role = new Role();
        role.setName(name);
        role.setSystem(false);
        role.setDeleted(deleted);
        role.setCreatedBy("TEST");
        role.setCreatedAt(Instant.now());
        return repository.save(role);
    }

    private Long permission(Long id, String name) {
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

        VPermissionList permissionListRow = new VPermissionList();
        permissionListRow.setPermissionId(id);
        permissionListRow.setName(name);
        permissionListRepository.save(permissionListRow);

        return id;
    }

    private void assignPermission(Long roleId, Long permissionId, boolean deleted) {
        RolePermission rolePermission = new RolePermission();
        rolePermission.setRoleId(roleId);
        rolePermission.setPermissionId(permissionId);
        rolePermission.setDeleted(deleted);
        rolePermission.setCreatedBy("TEST");
        rolePermission.setCreatedAt(Instant.now());
        rolePermissionRepository.save(rolePermission);
    }

    @Test
    void existsByLowerName_matchesCaseInsensitively() {
        role("Billing Admin", false);

        assertThat(repository.existsByLowerName("billing admin", null)).isTrue();
        assertThat(repository.existsByLowerName("BILLING ADMIN", null)).isTrue();
        assertThat(repository.existsByLowerName("unknown role", null)).isFalse();
    }

    @Test
    void existsByLowerName_ignoresDeletedRoles() {
        role("Archived Role", true);

        assertThat(repository.existsByLowerName("archived role", null)).isFalse();
    }

    @Test
    void existsByLowerName_excludesGivenRoleId() {
        Role saved = role("Support", false);

        assertThat(repository.existsByLowerName("support", saved.getRoleId())).isFalse();
        assertThat(repository.existsByLowerName("support", saved.getRoleId() + 1)).isTrue();
    }

    @Test
    void markAsDeleted_softDeletesRoleAndIsNoLongerFoundNotDeleted() {
        Role saved = role("Temporary", false);

        int updated = repository.markAsDeleted(saved.getRoleId());

        assertThat(updated).isEqualTo(1);
        assertThat(repository.findByIdNotDeleted(saved.getRoleId())).isEmpty();
        assertThat(repository.findById(saved.getRoleId())).isPresent();
    }

    @Test
    void findWithPermissions_returnsOneRowPerAssignedPermission() {
        Role saved = role("Billing Admin", false);
        Long permissionId = permission(10L, "roles:read:all");
        assignPermission(saved.getRoleId(), permissionId, false);

        var rows = repository.findWithPermissions(saved.getRoleId());

        assertThat(rows).extracting(RoleWithPermissionRow::name, RoleWithPermissionRow::permissionId,
                RoleWithPermissionRow::permissionName)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("Billing Admin", 10L,
                        "roles:read:all"));
    }

    @Test
    void findWithPermissions_excludesDeletedAssignments() {
        Role saved = role("Billing Admin", false);
        Long permissionId = permission(10L, "roles:read:all");
        assignPermission(saved.getRoleId(), permissionId, true);

        var rows = repository.findWithPermissions(saved.getRoleId());

        assertThat(rows).extracting(RoleWithPermissionRow::permissionId).containsExactly((Long) null);
    }

    @Test
    void findWithPermissions_returnsRoleRowWithNullPermission_whenNoPermissionsEverAssigned() {
        Role saved = role("Billing Admin", false);

        var rows = repository.findWithPermissions(saved.getRoleId());

        assertThat(rows).extracting(RoleWithPermissionRow::name, RoleWithPermissionRow::permissionId)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("Billing Admin", null));
    }

    @Test
    void findWithPermissions_returnsEmpty_whenRoleMissingOrDeleted() {
        assertThat(repository.findWithPermissions(-1L)).isEmpty();
    }
}
