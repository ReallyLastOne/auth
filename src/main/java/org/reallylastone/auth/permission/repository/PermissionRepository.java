package org.reallylastone.auth.permission.repository;

import java.util.Collection;

import org.reallylastone.auth.permission.domain.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    long countByPermissionIdIn(Collection<Long> permissionIds);
}
