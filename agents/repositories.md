# Repositories

- Every repository is a Spring Data JPA interface. All persistence access goes through a repository's derived method or `@Query`.
- An owned, mutable, soft-deletable entity's repository extends `AuditableRepository<Entity, ID>` (from `common`), which already provides `markAsDeleted`, `restore`, `markAllAsDeleted`, `restoreAll`, `findByIdNotDeleted`, `findAllByIdNotDeleted`, `existsByIdNotDeleted`, `countByIdNotDeleted`, `countByIds`, `countByIdsNotDeleted`.
- A read-only view entity's repository is:
  ```java
  @Repository
  public interface VRoleListRepository
          extends JpaRepository<VRoleList, Long>, JpaSpecificationExecutor<VRoleList> {
  }
  ```
  — just the two generic interfaces. Filtering/pagination goes through `PageService` + `JpaSpecificationExecutor`.
- A simple lookup table (e.g. `Permission`) extends `JpaRepository<Entity, ID>` directly, plus derived-name methods as needed:
  ```java
  @Repository
  public interface PermissionRepository extends JpaRepository<Permission, Long> {
      long countByPermissionIdIn(Collection<Long> permissionIds);
  }
  ```
- Custom logic beyond a derived method name is a `@Query` with JPQL, using `#{#entityName}` so the query stays valid if the entity is ever renamed:
  ```java
  @Query("""
          select
              case when count(r) > 0 then true else false end
              from #{#entityName} r
          where lower(r.name) = lower(:name) and r.deleted = false
          and (:excludeId is null or r.roleId <> :excludeId)
          """)
  boolean existsByLowerName(String name, Long excludeId);
  ```
- A write through JPQL is `@Modifying(clearAutomatically = true, flushAutomatically = true)` plus `@Query`:
  ```java
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query("""
              update #{#entityName} rp
              set rp.deleted = true, rp.modifiedBy = :modifiedBy, rp.modifiedAt = :modifiedAt
              where rp.roleId = :roleId and rp.deleted = false
          """)
  void deleteByRoleId(Long roleId, String modifiedBy, Instant modifiedAt);
  ```
- A read DTO is loaded in one round-trip to the database, fetching only the columns the DTO needs. The mechanism is a JPA projection: a repository method whose return type is the DTO record itself, built with `@Query("select new <fully.qualified.Dto>(...)")` across a join:
  ```java
  @Query("""
          select new org.reallylastone.auth.permission.domain.dto.SimplePermissionReadDto(
              v.permissionId,
              v.name
          )
          from #{#entityName} rp
          join VPermissionList v on v.permissionId = rp.permissionId
          where rp.roleId = :roleId and rp.deleted = false
          """)
  List<SimplePermissionReadDto> findAssignedPermissions(Long roleId);
  ```
- `nativeQuery = true` is a last resort, only when the SQL has no JPQL equivalent (e.g. `INSERT ... ON CONFLICT ... WHERE ... DO NOTHING`):
  ```java
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(value = """
          INSERT INTO auth.user_roles (user_id, role_id, created_by)
          SELECT CAST(:userId AS uuid), r.role_id, 'SYSTEM'
          FROM auth.roles r
          WHERE r.name IN (:roles)
          ON CONFLICT (user_id, role_id) WHERE deleted = false DO NOTHING
          """, nativeQuery = true)
  int assignRoles(String userId, Collection<String> roles);
  ```
