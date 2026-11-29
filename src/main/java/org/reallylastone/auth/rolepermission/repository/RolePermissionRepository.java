package org.reallylastone.auth.rolepermission.repository;

import java.time.Instant;

import org.reallylastone.auth.rolepermission.domain.entity.RolePermission;
import org.reallylastone.common.repository.AuditableRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RolePermissionRepository extends AuditableRepository<RolePermission, Long> {
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
                update #{#entityName} rp
                set rp.deleted = true, rp.modifiedBy = :modifiedBy, rp.modifiedAt = :modifiedAt
                where rp.roleId = :roleId and rp.deleted = false
            """)
    void deleteByRoleId(Long roleId, String modifiedBy, Instant modifiedAt);
}
