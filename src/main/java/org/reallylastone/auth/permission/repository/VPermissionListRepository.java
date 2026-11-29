package org.reallylastone.auth.permission.repository;

import org.reallylastone.auth.permission.domain.entity.VPermissionList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface VPermissionListRepository
        extends JpaRepository<VPermissionList, Long>, JpaSpecificationExecutor<VPermissionList> {
}
