# DTOs

- The preferred shape for a DTO is a `record`.
- Lives under `domain.dto` of its feature package.
- A resource gets its own `XCreateDto` and `XUpdateDto`, declared as two separate records, even when their fields would be identical — they evolve independently (e.g. `XUpdateDto` gains a `version` field).
- Every wire boundary (controller/service parameter or return type) uses a DTO, or a `ViewEntity` for list endpoints (see `entities.md`/`controllers.md`).
- Validation annotations go directly on record components: `@NotNull`, `@NotBlank`, `@Size(max = ...)`.
- A technical/structural check that doesn't fit a single-component Jakarta annotation (a cross-field invariant, a check spanning multiple components) is an `@AssertTrue`/`@AssertFalse` method on the record, with `message = "{code}"` resolving a key added to `src/main/resources/messages/messages.properties`:
  ```java
  public record XDto(Integer min, Integer max) {
      @AssertTrue(message = "{x.range.invalid}")
      boolean isRangeValid() {
          return min == null || max == null || min <= max;
      }
  }
  ```
- Checking whether a referenced id (a permission id, a role id, ...) actually exists is a service concern, since it needs a repository lookup — see `services.md`.
- A compact constructor holds the DTO's one allowed piece of logic: input normalization (e.g. trimming strings):
  ```java
  public record RoleCreateDto(@NotBlank @Size(max = 255) String name,
          @NotNull Set<@NotNull Long> permissionIds) {
      public RoleCreateDto {
          name = name == null ? null : name.strip();
      }
  }
  ```
- An update DTO carries the optimistic-lock version alongside the fields being changed:
  ```java
  public record RoleUpdateDto(@NotBlank @Size(max = 255) String name, @NotNull Long version,
          @NotNull Set<@NotNull Long> permissionIds) {
      public RoleUpdateDto {
          name = name == null ? null : name.strip();
      }
  }
  ```
- A read DTO composing nested data nests other DTOs directly:
  ```java
  public record RoleReadDto(Long id, String name, Long version,
          List<SimplePermissionReadDto> permissions) {
  }
  ```
- A minimal `{id, name}` projection used for dropdowns/selection lists is its own tiny record, named `SimpleXReadDto`, shared across every feature that needs it:
  ```java
  public record SimpleRoleReadDto(Long id, String name) {
  }
  ```
- A write DTO carrying a set of ids to replace is named `XsWriteDto`:
  ```java
  public record UserRolesWriteDto(@NotNull Set<@NotNull Long> roleIds) {
  }
  ```
