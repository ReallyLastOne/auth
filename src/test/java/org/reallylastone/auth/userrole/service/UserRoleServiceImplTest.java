package org.reallylastone.auth.userrole.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reallylastone.auth.role.service.RoleService;
import org.reallylastone.auth.userrole.domain.dto.UserRoleReadDto;
import org.reallylastone.auth.userrole.domain.dto.UserRolesWriteDto;
import org.reallylastone.auth.userrole.domain.entity.UserRole;
import org.reallylastone.auth.userrole.repository.UserRoleRepository;
import org.reallylastone.common.i18n.Messages;
import org.reallylastone.common.user.domain.entity.VUser;
import org.reallylastone.common.user.service.VUserService;

@ExtendWith(MockitoExtension.class)
class UserRoleServiceImplTest {

    @Mock
    private UserRoleRepository userRoleRepository;
    @Mock
    private VUserService vUserService;
    @Mock
    private RoleService roleService;
    @Mock
    private Messages messages;

    private UserRoleServiceImpl service;

    private static final String USER_ID = "11111111-1111-1111-1111-111111111111";

    @Test
    void update_replacesAssignments_whenUserAndRolesExist() {
        service = new UserRoleServiceImpl(userRoleRepository, vUserService, roleService, messages);
        UserRolesWriteDto dto = new UserRolesWriteDto(Set.of(1L, 2L));
        when(messages.getMessage("user.role.update.success")).thenReturn("Roles updated");

        var response = service.update(USER_ID, dto);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("Roles updated");
        verify(vUserService).requireExistsNotDeleted(USER_ID);
        verify(roleService).requireExistsNotDeleted(dto.roleIds());
        verify(userRoleRepository).deleteByUserId(eq(USER_ID), eq(USER_ID), any());

        ArgumentCaptor<List<UserRole>> captor = ArgumentCaptor.forClass(List.class);
        verify(userRoleRepository).saveAllAndFlush(captor.capture());
        assertThat(captor.getValue()).hasSize(2)
                .allSatisfy(ur -> assertThat(ur.getUserId()).isEqualTo(USER_ID))
                .extracting(UserRole::getRoleId)
                .containsExactlyInAnyOrder(1L, 2L);
    }

    @Test
    void get_splitsAssignedAndAvailableRoles() {
        service = new UserRoleServiceImpl(userRoleRepository, vUserService, roleService, messages);
        VUser user = new VUser();
        user.setUserId(USER_ID);
        user.setUsername("jdoe");
        when(vUserService.getById(USER_ID)).thenReturn(user);
        when(userRoleRepository.findRolesForUser(USER_ID)).thenReturn(List.of(
                new UserRoleReadDto(1L, "admin", true), new UserRoleReadDto(2L, "viewer", false)));

        var result = service.get(USER_ID);

        assertThat(result.userId()).isEqualTo(USER_ID);
        assertThat(result.username()).isEqualTo("jdoe");
        assertThat(result.assignedRoles()).extracting(org.reallylastone.auth.role.domain.dto.SimpleRoleReadDto::id)
                .containsExactly(1L);
        assertThat(result.availableRoles())
                .extracting(org.reallylastone.auth.role.domain.dto.SimpleRoleReadDto::id)
                .containsExactly(2L);
    }
}
