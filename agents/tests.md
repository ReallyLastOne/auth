# Tests

Tests run on JUnit 5, Mockito, and H2 only. Three kinds of test, each with a fixed suffix and a fixed shape.

## Unit tests — suffix `Test`, package mirrors `main`

- Plain JUnit 5 + Mockito via `@ExtendWith(MockitoExtension.class)`.
- One `@Mock` field per constructor dependency. Construct the class under test with `new XServiceImpl(dep1, dep2, ...)` in `@BeforeEach` (or inline per test), arguments in the exact order of the impl's constructor fields.
- A static utility call (e.g. `UserUtils.hasAuthority(...)`) is mocked with `Mockito.mockStatic(UserUtils.class)` opened in `@BeforeEach`, closed in `@AfterEach`:
  ```java
  private MockedStatic<UserUtils> userUtils;

  @BeforeEach
  void setUp() {
      service = new RoleServiceImpl(repository, messages, pageService, vRoleListRepository,
              roleMapper, userRoleRepository, rolePermissionRepository, permissionRepository);
      userUtils = Mockito.mockStatic(UserUtils.class);
  }

  @AfterEach
  void tearDown() {
      userUtils.close();
  }
  ```
- Test method name: `methodName_expectedBehavior_condition()`, matching the service's method name (see `services.md`), e.g. `create_throwsBadRequest_whenNameAlreadyTaken`, `get_returnsRoleWithAssignedPermissions`.
- Assert both the returned value/thrown exception type+message and any side-effecting call via `verify(...)`, e.g.:
  ```java
  @Test
  void create_throwsBadRequest_whenNameAlreadyTaken() {
      RoleCreateDto dto = new RoleCreateDto("Existing", Set.of(1L));
      when(repository.existsByLowerName("Existing", null)).thenReturn(true);
      when(messages.getMessage("role.name.taken")).thenReturn("Name taken");

      assertThatThrownBy(() -> service.create(dto)).isInstanceOf(BadRequestException.class)
              .hasMessage("Name taken");

      verify(repository, never()).save(any());
  }
  ```
- A unit test targets a method with branching or logic to verify. A pure one-line delegation (e.g. a service method that only calls `pageService.getPage(request, repo)` and returns it) is exercised through the delegate's own tests.

## Integration tests — suffix `IT`, for hand-written repository queries (custom JPQL)

- `@DataJpaTest` + `@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)` + `@ActiveProfiles("test")` + `@ContextConfiguration(classes = AuthApplication.class)`.
- `@ContextConfiguration(classes = AuthApplication.class)` is explicit on every `*IT` class. Spring's default configuration-class lookup walks up the package hierarchy, and the nested `TestApplication` inside a sibling web slice test (see "Web slice tests" below) sits in a parent package of some `*IT` classes — pinning `AuthApplication` directly keeps the repository test's context independent of which other test classes happen to exist nearby.
- Foreign-key-backed fixtures use the entity graph `AuthApplication`'s full `@EntityScan` provides: saving a `RolePermission` row inserts matching `Role`/`Permission` rows first (and `Permission` needs its own `Resource`/`Action`/`Scope` rows), saving a `UserRole` row inserts a matching `User` row first. A table reachable only through `TestEntityManager.persist(...)` (no repository of its own, e.g. `Resource`/`Action`/`Scope`) is persisted that way instead.
- Backed by `src/test/resources/application-test.yaml`:
  ```yaml
  spring:
    datasource:
      url: jdbc:h2:mem:auth-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;INIT=CREATE SCHEMA IF NOT EXISTS AUTH
      driver-class-name: org.h2.Driver
      username: sa
      password:
    jpa:
      hibernate:
        ddl-auto: create-drop
      properties:
        hibernate:
          default_schema: auth
    flyway:
      enabled: false
  ```
  `@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)` makes `@DataJpaTest` use this file's datasource.
- This exercises the repository/JPQL layer against H2-generated tables shaped like the `@Entity`.
- Set `AuditableEntity` fields (`createdBy`, `createdAt`) directly on the test fixture:
  ```java
  private Role role(String name, boolean deleted) {
      Role role = new Role();
      role.setName(name);
      role.setSystem(false);
      role.setDeleted(deleted);
      role.setCreatedBy("TEST");
      role.setCreatedAt(Instant.now());
      return repository.save(role);
  }
  ```
- Write one `IT` per repository with custom `@Query` methods, one `@Test` per behavior the query encodes (case-insensitivity, soft-delete filtering, an excluded-id branch, etc.) — see `repositories.md` for what counts as "custom".
- A repository method with `nativeQuery = true` written in Postgres-specific SQL (`ON CONFLICT (...) DO NOTHING`, e.g. `UserRepository.insertIfAbsent`, `UserRoleRepository.assignRoles`) has no `*IT` test.

## Web slice tests — suffix `Test`, matching the controller's name

- `@WebMvcTest(XController.class)` + `@AutoConfigureMockMvc(addFilters = false)`.
- Anchor the slice's `@SpringBootConfiguration` to a bare nested test application via `@ContextConfiguration`:
  ```java
  @ContextConfiguration(classes = RoleControllerTest.TestApplication.class)
  class RoleControllerTest {
      @SpringBootApplication
      static class TestApplication {
      }
      ...
  }
  ```
- Import the controller's cross-cutting beans directly — `MessageSourceConfig`, `Messages`, `GlobalControllerAdvice`:
  ```java
  @Import({MessageSourceConfig.class, Messages.class, GlobalControllerAdvice.class})
  ```
- The service dependency is `@MockitoBean`, stubbed per test with Mockito.
- Every assertion checks both the HTTP status and the response body:
  ```java
  @Test
  void getRole_returns404_whenRoleMissing() throws Exception {
      when(roleService.get(99L)).thenThrow(new ResourceNotFoundException("role.not.found"));

      mockMvc.perform(get("/api/auth/roles/99")).andExpect(status().isNotFound())
              .andExpect(jsonPath("$.status").value("error"))
              .andExpect(jsonPath("$.message").value("Role not found."));
  }
  ```
- A validation test (blank/missing required field) asserts `400` plus the body `GlobalControllerAdvice`'s validation handler produces:
  ```java
  @Test
  void createRole_returns400_whenNameBlank() throws Exception {
      mockMvc.perform(post("/api/auth/roles").contentType(MediaType.APPLICATION_JSON).content("""
              {"name":"","permissionIds":[1]}
              """)).andExpect(status().isBadRequest())
              .andExpect(jsonPath("$.status").value("error"))
              .andExpect(jsonPath("$.message")
                      .value("An unexpected error occurred. Please try again later."));
  }
  ```
- This layer tests request mapping, serialization, and validation.

## Gradle/build notes relevant to running these

- Test dependencies come from the existing `version-catalog` aliases already wired into `auth/build.gradle`: `spring-boot-test`, `spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`, `spring-boot-starter-security-oauth2-resource-server-test`, `mockito-junit-jupiter`, `h2` (`testRuntimeOnly`). JUnit itself comes transitively through these starters.
- `processTestAot` (wired in by the GraalVM Native Build Tools plugin) is disabled in `build.gradle`:
  ```groovy
  tasks.named('processTestAot') {
      enabled = false
  }
  ```
