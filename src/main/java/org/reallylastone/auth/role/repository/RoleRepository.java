package org.reallylastone.auth.role.repository;

import java.util.List;

import org.reallylastone.auth.role.domain.entity.Role;
import org.reallylastone.common.repository.AuditableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends AuditableRepository<Role, Long> {
    @Query("""
            select
                case when count(r) > 0 then true else false end
                from #{#entityName} r
            where lower(r.name) = lower(:name) and r.deleted = false
            and (:excludeId is null or r.roleId <> :excludeId)
            """)
    boolean existsByLowerName(String name, Long excludeId);

    @Query("""
            select new org.reallylastone.auth.role.repository.RoleWithPermissionRow(
                r.roleId, r.name, r.version, v.permissionId, v.name
            )
            from #{#entityName} r
            left join RolePermission rp on rp.roleId = r.roleId and rp.deleted = false
            left join VPermissionList v on v.permissionId = rp.permissionId
            where r.roleId = :roleId and r.deleted = false
            """)
    List<RoleWithPermissionRow> findWithPermissions(Long roleId);
}
