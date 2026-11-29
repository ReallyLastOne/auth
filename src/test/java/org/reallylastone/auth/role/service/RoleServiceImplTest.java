package org.reallylastone.auth.role.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reallylastone.auth.permission.repository.PermissionRepository;
import org.reallylastone.auth.role.domain.dto.RoleCreateDto;
import org.reallylastone.auth.role.domain.dto.RoleReadDto;
import org.reallylastone.auth.role.domain.dto.RoleUpdateDto;
import org.reallylastone.auth.role.domain.entity.Role;
import org.reallylastone.auth.role.domain.entity.VRoleList;
import org.reallylastone.auth.role.repository.RoleRepository;
import org.reallylastone.auth.role.repository.RoleWithPermissionRow;
import org.reallylastone.auth.role.repository.VRoleListRepository;
import org.reallylastone.auth.rolepermission.repository.RolePermissionRepository;
import org.reallylastone.auth.userrole.repository.UserRoleRepository;
import org.reallylastone.auth.utils.Permissions;
import org.reallylastone.common.exception.BadRequestException;
import org.reallylastone.common.exception.ConflictException;
import org.reallylastone.common.exception.ResourceNotFoundException;
import org.reallylastone.common.i18n.Messages;
import org.reallylastone.common.page.model.DataPage;
import org.reallylastone.common.page.query.QueryPageRequest;
import org.reallylastone.common.page.service.PageService;
import org.reallylastone.common.utils.UserUtils;

@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

    @Mock
    private RoleRepository repository;
    @Mock
    private Messages messages;
    @Mock
    private PageService pageService;
    @Mock
    private VRoleListRepository vRoleListRepository;
    @Mock
    private RoleMapper roleMapper;
    @Mock
    private UserRoleRepository userRoleRepository;
    @Mock
    private RolePermissionRepository rolePermissionRepository;
    @Mock
    private PermissionRepository permissionRepository;

    private RoleServiceImpl service;

    private MockedStatic<UserUtils> userUtils;

    @BeforeEach
    void setUp() {
        service = new RoleServiceImpl(repository, messages, pageService, vRoleListRepository,
                roleMapper, userRoleRepository, rolePermissionRepository, permissionRepository);
        userUtils = org.mockito.Mockito.mockStatic(UserUtils.class);
    }

    @AfterEach
    void tearDown() {
        userUtils.close();
    }

    private Role existingRole(Long id, boolean system, long version) {
        Role role = new Role();
        role.setRoleId(id);
        role.setName("role-" + id);
        role.setSystem(system);
        role.setVersion(version);
        role.setDeleted(false);
        return role;
    }

    @Test
    void getRoles_forcesCanEditAndCanDeleteFalse_whenUserCannotModify() {
        userUtils.when(() -> UserUtils.hasAuthority(Permissions.ROLES_MODIFY_ALL)).thenReturn(false);
        VRoleList row = new VRoleList();
        row.setCanEdit(true);
        row.setCanDelete(true);
        QueryPageRequest request = new QueryPageRequest();

        when(pageService.getPage(eq(request), eq(vRoleListRepository), any(Consumer.class)))
                .thenAnswer(invocation -> {
                    Consumer<VRoleList> customizer = invocation.getArgument(2);
                    customizer.accept(row);
                    return new DataPage<>(List.of(row), 1, 1, 1, 20, 0, true, true);
                });

        DataPage<VRoleList> result = service.find(request);

        assertThat(result.getContent()).containsExactly(row);
        assertThat(row.isCanEdit()).isFalse();
        assertThat(row.isCanDelete()).isFalse();
    }

    @Test
    void getRoles_keepsOriginalFlags_whenUserCanModify() {
        userUtils.when(() -> UserUtils.hasAuthority(Permissions.ROLES_MODIFY_ALL)).thenReturn(true);
        VRoleList row = new VRoleList();
        row.setCanEdit(true);
        row.setCanDelete(false);
        QueryPageRequest request = new QueryPageRequest();

        when(pageService.getPage(eq(request), eq(vRoleListRepository), any(Consumer.class)))
                .thenAnswer(invocation -> {
                    Consumer<VRoleList> customizer = invocation.getArgument(2);
                    customizer.accept(row);
                    return new DataPage<>(List.of(row), 1, 1, 1, 20, 0, true, true);
                });

        service.find(request);

        assertThat(row.isCanEdit()).isTrue();
        assertThat(row.isCanDelete()).isFalse();
    }

    @Test
    void getRole_returnsDtoTheMapperProduces() {
        var rows = List.of(new RoleWithPermissionRow(1L, "role-1", 3L, 10L, "perm"));
        when(repository.findWithPermissions(1L)).thenReturn(rows);
        var mapped = new RoleReadDto(1L, "role-1", 3L, List.of());
        when(roleMapper.toReadDto(rows)).thenReturn(mapped);

        var result = service.get(1L);

        assertThat(result).isSameAs(mapped);
    }

    @Test
    void getRole_throwsNotFound_whenRoleMissing() {
        when(repository.findWithPermissions(1L)).thenReturn(List.of());

        assertThatThrownBy(() -> service.get(1L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createRole_savesRoleAndPermissions_whenValid() {
        RoleCreateDto dto = new RoleCreateDto("New role", Set.of(1L, 2L));
        when(repository.existsByLowerName("New role", null)).thenReturn(false);
        when(permissionRepository.countByPermissionIdIn(dto.permissionIds())).thenReturn(2L);
        Role mapped = new Role();
        when(roleMapper.toEntity(any(Role.class), eq(dto))).thenReturn(mapped);
        Role saved = existingRole(5L, false, 0L);
        when(repository.save(mapped)).thenReturn(saved);
        when(messages.getMessage("role.created")).thenReturn("Role created");

        var response = service.create(dto);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("Role created");
        assertThat(response.getParams()).containsEntry("id", 5L);
        ArgumentCaptor<List<org.reallylastone.auth.rolepermission.domain.entity.RolePermission>> captor =
                ArgumentCaptor.forClass(List.class);
        verify(rolePermissionRepository).saveAllAndFlush(captor.capture());
        assertThat(captor.getValue()).hasSize(2)
                .allSatisfy(rp -> assertThat(rp.getRoleId()).isEqualTo(5L));
    }

    @Test
    void createRole_throwsBadRequest_whenNameAlreadyTaken() {
        RoleCreateDto dto = new RoleCreateDto("Existing", Set.of(1L));
        when(repository.existsByLowerName("Existing", null)).thenReturn(true);
        when(messages.getMessage("role.name.taken")).thenReturn("Name taken");

        assertThatThrownBy(() -> service.create(dto)).isInstanceOf(BadRequestException.class)
                .hasMessage("Name taken");

        verify(repository, never()).save(any());
    }

    @Test
    void createRole_throwsBadRequest_whenPermissionsInvalid() {
        RoleCreateDto dto = new RoleCreateDto("New role", Set.of(1L, 2L));
        when(repository.existsByLowerName("New role", null)).thenReturn(false);
        when(permissionRepository.countByPermissionIdIn(dto.permissionIds())).thenReturn(1L);
        when(messages.getMessage("role.permission.invalid")).thenReturn("Invalid permissions");

        assertThatThrownBy(() -> service.create(dto)).isInstanceOf(BadRequestException.class)
                .hasMessage("Invalid permissions");

        verify(repository, never()).save(any());
    }

    @Test
    void updateRole_updatesRoleAndReplacesPermissions_whenValid() {
        Role role = existingRole(1L, false, 2L);
        RoleUpdateDto dto = new RoleUpdateDto("Updated", 2L, Set.of(3L));
        when(repository.findByIdNotDeleted(1L)).thenReturn(Optional.of(role));
        when(repository.existsByLowerName("Updated", 1L)).thenReturn(false);
        when(permissionRepository.countByPermissionIdIn(dto.permissionIds())).thenReturn(1L);
        when(roleMapper.toEntity(role, dto)).thenReturn(role);
        when(messages.getMessage("role.updated")).thenReturn("Role updated");

        var response = service.update(1L, dto);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("Role updated");
        verify(rolePermissionRepository).deleteByRoleId(eq(1L), isNull(), any());
        verify(rolePermissionRepository).saveAllAndFlush(any());
    }

    @Test
    void updateRole_throwsConflict_whenVersionMismatch() {
        Role role = existingRole(1L, false, 5L);
        RoleUpdateDto dto = new RoleUpdateDto("Updated", 2L, Set.of(3L));
        when(repository.findByIdNotDeleted(1L)).thenReturn(Optional.of(role));

        assertThatThrownBy(() -> service.update(1L, dto)).isInstanceOf(ConflictException.class);
    }

    @Test
    void updateRole_throwsBadRequest_whenRoleIsSystem() {
        Role role = existingRole(1L, true, 2L);
        RoleUpdateDto dto = new RoleUpdateDto("Updated", 2L, Set.of(3L));
        when(repository.findByIdNotDeleted(1L)).thenReturn(Optional.of(role));
        when(messages.getMessage("role.system.forbidden")).thenReturn("System role cannot be modified");

        assertThatThrownBy(() -> service.update(1L, dto)).isInstanceOf(BadRequestException.class)
                .hasMessage("System role cannot be modified");
    }

    @Test
    void deleteRole_marksAsDeleted_whenNotSystemAndNotInUse() {
        Role role = existingRole(1L, false, 0L);
        when(repository.findByIdNotDeleted(1L)).thenReturn(Optional.of(role));
        when(userRoleRepository.existsByRoleIdAndDeletedFalse(1L)).thenReturn(false);
        when(repository.markAsDeleted(1L)).thenReturn(1);
        when(messages.getMessage("role.deleted")).thenReturn("Role deleted");

        var response = service.delete(1L);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getParams()).containsEntry("id", 1L);
    }

    @Test
    void deleteRole_throwsBadRequest_whenRoleIsSystem() {
        Role role = existingRole(1L, true, 0L);
        when(repository.findByIdNotDeleted(1L)).thenReturn(Optional.of(role));
        when(messages.getMessage("role.system.forbidden")).thenReturn("System role cannot be modified");

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(BadRequestException.class);
        verify(repository, never()).markAsDeleted(anyLong());
    }

    @Test
    void deleteRole_throwsBadRequest_whenRoleInUse() {
        Role role = existingRole(1L, false, 0L);
        when(repository.findByIdNotDeleted(1L)).thenReturn(Optional.of(role));
        when(userRoleRepository.existsByRoleIdAndDeletedFalse(1L)).thenReturn(true);
        when(messages.getMessage("role.in.use")).thenReturn("Role is in use");

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(BadRequestException.class)
                .hasMessage("Role is in use");
        verify(repository, never()).markAsDeleted(anyLong());
    }
}
