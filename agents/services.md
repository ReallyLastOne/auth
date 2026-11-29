# Services

- Every service is an interface plus `XServiceImpl`, same `service` package.
- `@Service @RequiredArgsConstructor @Slf4j` on the impl. Constructor injection only.
- Authorization enforcement (`@PreAuthorize`) lives on the controller method — see `controllers.md`.
- A service managing a soft-deletable, auditable entity extends `AuditableService<Entity, ID, Repository>` and implements:
  ```java
  @Override
  public DeletableMessages getDeletableMessages() {
      return DeletableMessages.of("role.not.found");
  }
  ```
- `@Transactional` goes on each mutating method only: `create`, `update`, `delete`.
- A business-rule violation throws `BadRequestException(messages.getMessage("<code>"))`, with the code added to `src/main/resources/messages/messages.properties`.
- The mapper is a MapStruct interface living in the same `service` package. Every shape conversion lives there — entity↔DTO, a repository projection row (or list of rows, see `repositories.md`) into a DTO, a flat row list grouped into a nested structure. A conversion plain MapStruct field-matching can generate is an abstract method; a conversion it cannot (grouping/aggregating multiple rows into one DTO, combining fields with custom logic) is a `default` method on the same interface — the conversion still lives in the mapper, with the service calling it as a single step:
  ```java
  @Mapper(componentModel = "spring")
  public interface RoleMapper {
      Role toEntity(@MappingTarget Role role, RoleUpdateDto dto);
      Role toEntity(@MappingTarget Role role, RoleCreateDto dto);

      default RoleReadDto toReadDto(List<RoleWithPermissionRow> rows) {
          var permissions = rows.stream().filter(row -> row.permissionId() != null)
                  .map(row -> new SimplePermissionReadDto(row.permissionId(), row.permissionName()))
                  .toList();

          var first = rows.getFirst();
          return new RoleReadDto(first.roleId(), first.name(), first.version(), permissions);
      }
  }
  ```

## Method naming

Service method names state the operation only. The entity is already identified by the service's own name (`RoleService`), so the method itself is just `find`/`get`/`create`/`update`/`delete`.

| Operation | Name | Signature shape |
|---|---|---|
| Paginated/filtered list | `find` | `DataPage<VXList> find(QueryPageRequest request)` |
| Single read | `get` | `XReadDto get(ID id)` |
| Create | `create` | `GenericResponse<Void> create(XCreateDto request)` |
| Update | `update` | `GenericResponse<Void> update(ID id, XUpdateDto request)` |
| Delete | `delete` | `GenericResponse<Void> delete(ID id)` |

This applies to the service's own public interface methods. Inherited generic methods from `AuditableService`/`DeletableService` in `common` (`getById`, `findById`, `getNotDeletedById`, `markAsDeleted`, `requireExistsNotDeleted`, ...) already follow this convention.

`get(id)` loads a single repository projection query (see `repositories.md`) and hands the result straight to the mapper, returning the DTO it produces:

```java
@Override
public RoleReadDto get(Long roleId) {
    var rows = repository.findWithPermissions(roleId);
    if (rows.isEmpty()) {
        throw new ResourceNotFoundException(getDeletableMessages().notFound());
    }

    return roleMapper.toReadDto(rows);
}
```

## Reference: list endpoint's service side

```java
public interface RoleService extends AuditableService<Role, Long, RoleRepository> {
    DataPage<VRoleList> find(QueryPageRequest request);

    RoleReadDto get(Long roleId);

    GenericResponse<Void> create(RoleCreateDto request);

    GenericResponse<Void> update(Long roleId, RoleUpdateDto request);

    GenericResponse<Void> delete(Long roleId);
}
```

```java
@Override
public DataPage<VRoleList> find(QueryPageRequest request) {
    boolean canModify = UserUtils.hasAuthority(Permissions.ROLES_MODIFY_ALL);

    return pageService.getPage(request, vRoleListRepository, c -> {
        c.setCanDelete(c.isCanDelete() && canModify);
        c.setCanEdit(c.isCanEdit() && canModify);
    });
}
```

A list is produced via `PageService.getPage(request, viewRepository, [specification,] [customizer])` against the feature's `V*ListRepository` (`JpaRepository<VXList, ID> extends JpaSpecificationExecutor<VXList>`), returning the `DataPage<T>` it hands back.

## Reference: mutation methods

```java
@Override
@Transactional
public GenericResponse<Void> create(RoleCreateDto dto) {
    if (repository.existsByLowerName(dto.name(), null)) {
        throw new BadRequestException(messages.getMessage("role.name.taken"));
    }
    requirePermissionsExist(dto.permissionIds());

    Role entity = roleMapper.toEntity(new Role(), dto);
    var saved = repository.save(entity);

    savePermissions(saved.getRoleId(), dto.permissionIds());

    return GenericResponse.successWithId(messages.getMessage("role.created"), saved.getRoleId());
}
```

`create`/`update` return `GenericResponse.successWithId(message, id)`; a mutation with no id to report back returns `GenericResponse.success(message)`.
