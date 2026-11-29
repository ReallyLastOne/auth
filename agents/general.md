# General

## Comments

- Code carries no comments. Identifiers carry the meaning instead.
- A comment does not explain what code does.
- A comment does not describe code.

## Workflow

- Every file created or modified is staged with `git add` as part of the same change.
- A schema change (new column, table, view) is a Flyway migration added in the separate `../infrastructure` repo (`common-postgresql-db/migrations/`).
- Dependencies and their versions come from the shared `version-catalog` project, referenced in `build.gradle` through `libs.*` aliases.
