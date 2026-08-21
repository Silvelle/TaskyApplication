# TaskyApplication agent guide

## Start here

- Read `docs/ARCHITECTURE.md` before changing module dependencies or moving types.
- Read `docs/COMPOSE.md` and invoke `$tasky-compose-ui` for Compose UI work.
- Read `docs/DESIGN_SYSTEM.md` before adding colors, dimensions, typography, or reusable UI.
- Read `docs/TESTING.md` before choosing verification commands.
- Treat the docs as a description of the inspected checkout, not as an aspirational architecture. Preserve explicit `Uncertain` and `Incomplete` labels until code or a user decision resolves them.

## Repository facts

- This is one Gradle build containing Android application/library modules and Java 17 Kotlin/JVM Ktor modules.
- The Android app uses Jetpack Compose, Hilt, Room, coroutines/Flow, Kotlin serialization, and Navigation 3.
- Shared wire DTOs live in `:shared:api`; server-only authentication contracts live in `:server:auth`.
- Keep the existing `presistence` spelling in paths and Gradle project names unless the user explicitly requests a rename.
- Several modules are scaffolds or are not wired into a runtime. Do not infer a dependency or runtime flow from a directory name alone; confirm it in `settings.gradle.kts`, module build files, and call sites.

## Working method

1. Inspect `git status --short` and preserve unrelated user changes.
2. Locate the owning module and its declared dependencies before editing.
3. Trace the real call path and nearest tests. Do not use empty files, placeholder tests, or unused classes as conventions.
4. Make the smallest change that satisfies the request. Do not migrate neighboring scaffold modules or normalize names incidentally.
5. Run the narrowest relevant check first, then broaden only when useful and affordable.
6. Report exactly what passed, failed, or was not run. A pre-existing failure is part of the handoff, not permission to repair it.

## Module and build boundaries

- Prefer the existing `tasky.*` convention plugin when a module already uses it. Some scaffold modules still use raw Android plugins and Java 11 options; do not migrate them without scope and verification.
- Do not add AndroidX, Compose, Room, Hilt Android, or Android client dependencies to `:shared:api` or `:server:*`.
- Keep secrets and PostgreSQL configuration out of Android modules and checked-in source values.
- Do not create reverse dependencies to reach implementation types. Re-check the current Gradle graph before proposing a new edge.
- Existing server migrations are versioned `V1` through `V3`, but their runtime integration is incomplete in this checkout. Determine migration compatibility before editing an existing migration or adding a new one.

## Compose work

- Use the repo skill at `.agents/skills/tasky-compose-ui/SKILL.md`.
- Match the grounded auth screens in `feature/auth/impl/.../SignInScreen.kt` and `SignUpScreen.kt`, with shared controls in `AuthComponents.kt`. Reuse the grounded visual tokens in `:designsystem`; do not assume its light auth palette replaces the app-owned Material theme.
- Do not treat the empty notes screen/editor classes as templates.
- Preserve state and validation ownership at the caller boundary when working on auth UI; the screens accept immutable state and event callbacks.
- Add or update previews for meaningful visual states when changing a previewed component.

## Project-scoped agents

When the user explicitly requests delegation or parallel agent work, use the narrowest fitting role:

- `scout`: read-only repository mapping and evidence gathering.
- `implementer`: scoped implementation after ownership and boundaries are known.
- `reviewer`: read-only, finding-first review of a diff or proposed change.
- `verifier`: runs targeted checks and reports evidence without editing source.

Do not run multiple write-capable agents against overlapping files. The primary agent remains responsible for resolving contradictions and presenting one coherent result.

## Review priorities

- Correctness and behavior regressions.
- Module ownership and dependency direction.
- Persistence/schema compatibility and serialized wire compatibility.
- Coroutine lifecycle, Flow collection, and deterministic tests.
- Compose state ownership, accessibility semantics, insets, and preview coverage.
- Missing focused tests. Avoid style-only findings unless they obscure a defect.
