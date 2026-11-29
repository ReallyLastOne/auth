# JPA entities

- Plain data holders: `@Getter @Setter` (Lombok) for fields, with a blank instance obtained through the implicit public default no-arg constructor (`new Role()`, then setters).
- `@Table(name = "snake_case_table_name", schema = AUTH_SCHEMA)`, `AUTH_SCHEMA` imported statically from `org.reallylastone.common.utils.Constants`.
- Every table or view a service queries is mapped through a real `@Entity`.
- Every mapped scalar field carries an explicit `@Column(name = "snake_case_column_name")`, plus whichever of these the migration's column calls for:
  - `nullable = false` for a `NOT NULL` column.
  - `length = N` for a bounded `VARCHAR(N)` column:
    ```java
    @Column(name = "username", length = 50, nullable = false)
    private String username;
    ```
  - `columnDefinition = "uuid"` for a `String`-typed id/FK column backed by a Postgres `uuid` column — used where the value is also handled as a plain string elsewhere (e.g. the JWT subject/security principal):
    ```java
    @Column(name = "user_id", columnDefinition = "uuid")
    private String userId;
    ```
  - No `columnDefinition` for a `java.util.UUID`-typed column — Hibernate maps `UUID` to the database's native `uuid` type on its own:
    ```java
    @Column(name = "event_id", nullable = false, updatable = false)
    private UUID eventId;
    ```
  - `insertable = false, updatable = false` for a column the database populates on its own (a `DEFAULT` or trigger), never written by the application:
    ```java
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;
    ```
  - `@Enumerated(EnumType.STRING)` plus `length = N` sized to the longest constant, for an enum column:
    ```java
    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 20)
    private DataModificationAction action;
    ```
  - `@JdbcTypeCode(SqlTypes.JSON)`, Java type `Map<String, Object>`, for a JSON column:
    ```java
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload")
    private Map<String, Object> payload;
    ```
  - A plain `Long`/`boolean` column (no FK, no bound) needs none of the above, just the bare `@Column(name = "...")`:
    ```java
    @Column(name = "system")
    private boolean system;
    ```
- A mutable, owned entity extends `AuditableEntity` (gives `createdBy`, `createdAt`, `modifiedBy`, `modifiedAt`, `deleted`, `version`) and implements `HasId` with:
  ```java
  @Override
  public Long getId() {
      return roleId;
  }
  ```
- Primary key generation: `@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "role_seq")` + `@SequenceGenerator(name = "role_seq", sequenceName = "role_id_seq", allocationSize = 1)`. The sequence name matches the Flyway-created `<table singular>_id_seq`.
- A foreign key is declared as **both** a plain scalar column and a lazy relation:
  ```java
  @Column(name = "role_id", nullable = false)
  private Long roleId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "role_id", insertable = false, updatable = false)
  private Role role;
  ```
- A read-only SQL view is mapped as `@Entity @Immutable @Table(name = "v_x_list", schema = AUTH_SCHEMA)`, implements `ViewEntity`, with the view's own key column as the `@Id` and flat scalar fields matching the view's output columns.

## Reference: owned, mutable entity

```java
@Entity
@Getter
@Setter
@Table(name = "roles", schema = AUTH_SCHEMA)
public class Role extends AuditableEntity implements HasId, HasName {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "role_seq")
    @SequenceGenerator(name = "role_seq", sequenceName = "role_id_seq", allocationSize = 1)
    private Long roleId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "system")
    private boolean system;

    @Override
    public Long getId() {
        return roleId;
    }
}
```

## Reference: join/link entity (dual FK declaration)

```java
@Entity
@Table(name = "role_permissions", schema = AUTH_SCHEMA)
@Getter
@Setter
public class RolePermission extends AuditableEntity implements HasId {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "role_permission_seq")
    @SequenceGenerator(name = "role_permission_seq", sequenceName = "role_permission_id_seq",
            allocationSize = 1)
    @Column(name = "role_permission_id")
    private Long rolePermissionId;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", insertable = false, updatable = false)
    private Role role;

    @Column(name = "permission_id", nullable = false)
    private Long permissionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "permission_id", insertable = false, updatable = false)
    private Permission permission;

    @Override
    public Long getId() {
        return rolePermissionId;
    }
}
```

## Reference: read-only view entity

```java
@Entity
@Table(name = "v_role_list", schema = AUTH_SCHEMA)
@Getter
@Setter
@Immutable
public class VRoleList implements ViewEntity {
    @Id
    private Long roleId;

    private String name;

    private boolean system;

    private boolean canEdit;

    private boolean canDelete;
}
```
