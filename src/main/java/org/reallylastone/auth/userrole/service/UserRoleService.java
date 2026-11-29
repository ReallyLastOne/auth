package org.reallylastone.auth.userrole.service;

import org.reallylastone.auth.userrole.domain.dto.UserRolesReadDto;
import org.reallylastone.auth.userrole.domain.dto.UserRolesWriteDto;
import org.reallylastone.common.model.GenericResponse;

public interface UserRoleService {

    GenericResponse<Void> update(String userId, UserRolesWriteDto dto);

    UserRolesReadDto get(String userId);
}
