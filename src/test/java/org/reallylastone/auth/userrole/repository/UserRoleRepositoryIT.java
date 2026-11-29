package org.reallylastone.auth.userrole.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.assertj.core.groups.Tuple;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.reallylastone.auth.AuthApplication;
import org.reallylastone.auth.role.domain.entity.Role;
import org.reallylastone.auth.role.repository.RoleRepository;
import org.reallylastone.auth.user.domain.entity.User;
import org.reallylastone.auth.user.repository.UserRepository;
import org.reallylastone.auth.userrole.domain.dto.UserRoleReadDto;
import org.reallylastone.auth.userrole.domain.entity.UserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@ContextConfiguration(classes = AuthApplication.class)
class UserRoleRepositoryIT {

    @Autowired
    private UserRoleRepository repository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRepository userRepository;

    private static final String USER_ID = "11111111-1111-1111-1111-111111111111";

    @BeforeEach
    void setUpUser() {
        User user = new User();
        user.setUserId(USER_ID);
        user.setUsername("jdoe");
        user.setEmail("jdoe@example.com");
        user.setCreatedBy("TEST");
        user.setCreatedAt(Instant.now());
        userRepository.save(user);
    }

    private Role role(String name) {
        Role role = new Role();
        role.setName(name);
        role.setSystem(false);
        role.setCreatedBy("TEST");
        role.setCreatedAt(Instant.now());
        return roleRepository.save(role);
    }

    private UserRole userRole(Long roleId, boolean deleted) {
        UserRole userRole = new UserRole();
        userRole.setUserId(USER_ID);
        userRole.setRoleId(roleId);
        userRole.setDeleted(deleted);
        userRole.setCreatedBy("TEST");
        userRole.setCreatedAt(Instant.now());
        return repository.save(userRole);
    }

    @Test
    void findRolesForUser_marksAssignedRoleAndListsUnassignedRole() {
        Role assignedRole = role("admin");
        Role unassignedRole = role("viewer");
        userRole(assignedRole.getRoleId(), false);

        var result = repository.findRolesForUser(USER_ID);

        assertThat(result).extracting(UserRoleReadDto::roleId, UserRoleReadDto::assigned)
                .containsExactlyInAnyOrder(Tuple.tuple(assignedRole.getRoleId(), true),
                        Tuple.tuple(unassignedRole.getRoleId(), false));
    }

    @Test
    void findRolesForUser_treatsDeletedAssignmentAsUnassigned() {
        Role role = role("admin");
        userRole(role.getRoleId(), true);

        var result = repository.findRolesForUser(USER_ID);

        assertThat(result).extracting(UserRoleReadDto::assigned).containsExactly(false);
    }

    @Test
    void deleteByUserId_softDeletesActiveAssignments() {
        Role role = role("admin");
        UserRole assignment = userRole(role.getRoleId(), false);

        repository.deleteByUserId(USER_ID, "TEST", Instant.now());

        var updated = repository.findById(assignment.getUserRoleId()).orElseThrow();
        assertThat(updated.isDeleted()).isTrue();
    }
}
