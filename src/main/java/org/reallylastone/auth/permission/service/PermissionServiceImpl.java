package org.reallylastone.auth.permission.service;

import org.reallylastone.auth.permission.domain.entity.VPermissionList;
import org.reallylastone.auth.permission.repository.VPermissionListRepository;
import org.reallylastone.common.page.model.DataPage;
import org.reallylastone.common.page.query.QueryPageRequest;
import org.reallylastone.common.page.service.PageService;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PageService pageService;
    private final VPermissionListRepository vPermissionListRepository;

    @Override
    public DataPage<VPermissionList> find(QueryPageRequest request) {
        return pageService.getPage(request, vPermissionListRepository);
    }
}
