# Controllers

- `@RestController`, `@Slf4j`, `@RequiredArgsConstructor`, `@RequestMapping(AUTH_API_PREFIX + "/<resource>")`.
- One `private final XService service;` field, injected through the constructor Lombok generates via `@RequiredArgsConstructor`.
- Every endpoint has `@Operation(summary = "...")`.
- Every endpoint has `@PreAuthorize("hasAuthority('" + Permissions.X + "')")` directly on the controller method, referencing a constant from `org.reallylastone.auth.utils.Permissions`.
- Controller methods call the service with one line and return its result directly. Business logic and persistence live in the service. A controller method may also contain a simple authorization check beyond `@PreAuthorize`, or a purely technical check on a parameter that doesn't fit `@Valid` DTO validation (e.g. comparing a path variable against the authenticated principal).
- Service methods are named with the operation only (see `services.md`): `service.find(request)`, `service.get(id)`, `service.create(dto)`, `service.update(id, dto)`, `service.delete(id)`. The controller's own method names keep the subject (`getRoles`, `getRole`, `createRole`, ...) since they describe the HTTP operation for Swagger/readability.
- Path variables: `@PathVariable Long id` (or `String id` for UUID-as-string entities).
- Request bodies: `@RequestBody @Valid XCreateDto` / `@RequestBody @Valid XUpdateDto`.

## HTTP verb → method shape

| Verb | Mapping | Params | Return |
|---|---|---|---|
| GET (list) | `@GetMapping` | `@QueryRequest @Valid QueryPageRequest request` | `DataPage<VXList>` |
| GET (one) | `@GetMapping("/{id}")` | `@PathVariable Long id` | `XReadDto` |
| POST (create) | `@PostMapping` + `@ResponseStatus(HttpStatus.CREATED)` | `@RequestBody @Valid XCreateDto request` | `GenericResponse<Void>` |
| PUT (update) | `@PutMapping("/{id}")` | `@PathVariable Long id, @RequestBody @Valid XUpdateDto request` | `GenericResponse<Void>` |
| DELETE | `@DeleteMapping("/{id}")` | `@PathVariable Long id` | `GenericResponse<Void>` |

## Returning a list

```java
@GetMapping
@Operation(summary = "Returns a paginated list of roles")
@PreAuthorize("hasAuthority('" + Permissions.ROLES_READ_ALL + "')")
public DataPage<VRoleList> getRoles(@QueryRequest @Valid QueryPageRequest request) {
    return roleService.find(request);
}
```

`VRoleList` is the view entity for this listing (see `entities.md`). Pagination and filtering come entirely from `QueryPageRequest`'s own fields: `pageNumber`, `pageSize`, and an optional `rsql` filter string.

## Full reference controller

```java
@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(AUTH_API_PREFIX + "/roles")
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @Operation(summary = "Returns a paginated list of roles")
    @PreAuthorize("hasAuthority('" + Permissions.ROLES_READ_ALL + "')")
    public DataPage<VRoleList> getRoles(@QueryRequest @Valid QueryPageRequest request) {
        return roleService.find(request);
    }

    @GetMapping("/{roleId}")
    @Operation(summary = "Get role by ID")
    @PreAuthorize("hasAuthority('" + Permissions.ROLES_READ_ALL + "')")
    public RoleReadDto getRole(@PathVariable Long roleId) {
        return roleService.get(roleId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create role")
    @PreAuthorize("hasAuthority('" + Permissions.ROLES_MODIFY_ALL + "')")
    public GenericResponse<Void> createRole(@RequestBody @Valid RoleCreateDto request) {
        return roleService.create(request);
    }

    @PutMapping("/{roleId}")
    @Operation(summary = "Update role")
    @PreAuthorize("hasAuthority('" + Permissions.ROLES_MODIFY_ALL + "')")
    public GenericResponse<Void> updateRole(@PathVariable Long roleId,
            @RequestBody @Valid RoleUpdateDto request) {
        return roleService.update(roleId, request);
    }

    @DeleteMapping("/{roleId}")
    @Operation(summary = "Delete role")
    @PreAuthorize("hasAuthority('" + Permissions.ROLES_MODIFY_ALL + "')")
    public GenericResponse<Void> deleteRole(@PathVariable Long roleId) {
        return roleService.delete(roleId);
    }
}
```
