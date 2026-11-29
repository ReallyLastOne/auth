package org.reallylastone.auth.role.service;

import org.reallylastone.auth.role.domain.dto.RoleCreateDto;
import org.reallylastone.auth.role.domain.dto.RoleReadDto;
import org.reallylastone.auth.role.domain.dto.RoleUpdateDto;
import org.reallylastone.auth.role.domain.entity.Role;
import org.reallylastone.auth.role.domain.entity.VRoleList;
import org.reallylastone.auth.role.repository.RoleRepository;
import org.reallylastone.common.model.GenericResponse;
import org.reallylastone.common.page.model.DataPage;
import org.reallylastone.common.page.query.QueryPageRequest;
import org.reallylastone.common.service.AuditableService;

public interface RoleService extends AuditableService<Role, Long, RoleRepository> {
    DataPage<VRoleList> find(QueryPageRequest request);

    RoleReadDto get(Long roleId);

    GenericResponse<Void> create(RoleCreateDto request);

    GenericResponse<Void> update(Long roleId, RoleUpdateDto request);

    GenericResponse<Void> delete(Long roleId);
}
