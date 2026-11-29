package org.reallylastone.auth.permission.service;

import org.reallylastone.auth.permission.domain.entity.VPermissionList;
import org.reallylastone.common.page.model.DataPage;
import org.reallylastone.common.page.query.QueryPageRequest;

public interface PermissionService {
    DataPage<VPermissionList> find(QueryPageRequest request);
}
