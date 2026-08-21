# Testing and verification

## Current toolchain

- Gradle wrapper: 9.4.1.
- Required JDK: 17 or newer.
- JVM/unit tests: JUnit 4.
- Coroutine tests: `kotlinx-coroutines-test` where declared.
- Android instrumentation: AndroidX JUnit/runner, Espresso in scaffold modules, and Room in-memory tests in `:core:database`.
- Ktor route tests: `ktor-server-test-host` in `:server:app`.
- No repository-level lint, Detekt, ktlint, coverage, screenshot-test, or CI workflow configuration was found.

## Verified on 2026-08-20

### Passing

```bash
./gradlew projects --console=plain
./gradlew :shared:api:test :core:navigation:testDebugUnitTest :feature:auth:impl:assembleDebug --console=plain
./gradlew :designsystem:assembleDebug :feature:auth:impl:assembleDebug --console=plain
./gradlew :designsystem:lintDebug :feature:auth:impl:lintDebug :feature:auth:impl:testDebugUnitTest :core:navigation:testDebugUnitTest --console=plain
```

The first command verified the included project graph. The second verified shared auth DTO serialization tests, navigation unit tests, and compilation/assembly of the standalone auth Compose module. The final two commands verify the extracted design-system boundary plus focused auth assembly, lint, and unit-test tasks.

### Failing baseline

```bash
./gradlew :app:assembleDebug --console=plain
```

Fails in `:core:database:kspDebugKotlin`: `NoteEntity` declares both an entity-level composite primary key and `@PrimaryKey` on `ownerId`.

```bash
./gradlew :shared:api:test :server:auth:test :server:app:test --console=plain
```

Fails while compiling `:server:auth` because `AuthService.refresh` has no return statement.

Additional Android data/test source is visibly mid-refactor (numeric versus string note IDs, missing owner mapping, and syntax/type mismatches). Those errors may appear after the first Room KSP blocker is resolved. Do not claim the entire suite has only one failure.

## Test locations and intent

| Layer | Location | Current evidence |
| --- | --- | --- |
| Navigation | `core/navigation/src/test` | Real stack/navigation unit tests; passing in the verified command. |
| Shared wire DTOs | `shared/api/src/test` | JSON wire-shape tests; passing. |
| Server auth utility | `server/auth/src/test` | Refresh-token generator tests exist, but the module is blocked by incomplete `AuthService`. |
| Ktor app | `server/app/src/test` | Health/settings tests exist, but compilation is blocked through `:server:auth`. |
| Domain/data/ViewModel | `core/domain/src/test`, `core/data/src/test`, `feature/note/impl/src/test` | Substantive fakes/coroutine tests exist but are stale against the current note model. |
| Room | `core/database/src/androidTest` | In-memory DAO/converter tests exist; compilation is currently blocked and device execution was not attempted. |
| Compose UI | none | Test dependencies exist in `:app`, but no Compose UI tests were found. |
| Scaffold modules | multiple `ExampleUnitTest`/`ExampleInstrumentedTest` files | Generated placeholders; do not count as feature coverage. |

## Choosing a command

Start with the smallest command that compiles the affected ownership boundary:

```bash
# Shared serialized contracts
./gradlew :shared:api:test --console=plain

# Navigation state and stack behavior
./gradlew :core:navigation:testDebugUnitTest --console=plain

# Standalone auth Compose compilation/previews
./gradlew :designsystem:assembleDebug :feature:auth:impl:assembleDebug --console=plain

# Notes data/domain/presentation JVM tests (currently expected to fail during refactor)
./gradlew :core:data:testDebugUnitTest :core:domain:testDebugUnitTest :feature:note:impl:testDebugUnitTest --console=plain

# Server contracts/auth/routes (currently expected to fail at :server:auth compilation)
./gradlew :shared:api:test :server:auth:test :server:app:test --console=plain

# APK integration (currently expected to fail at Room KSP)
./gradlew :app:assembleDebug --console=plain
```

For Room instrumentation, compile first and run on a configured emulator/device only when device execution is in scope:

```bash
./gradlew :core:database:assembleDebugAndroidTest --console=plain
./gradlew :core:database:connectedDebugAndroidTest --console=plain
```

Do not report `assembleDebugAndroidTest` as device execution; it only builds the test APK.

## Test-writing patterns evidenced in the repo

- Use fake repositories backed by `MutableStateFlow` for domain/ViewModel unit tests.
- Use `runTest`, `runCurrent`, and `advanceUntilIdle` for deterministic coroutine work.
- Keep `MainDispatcherRule` (or an equivalent main-dispatcher replacement) for `viewModelScope` tests.
- Use an in-memory Room database and close it in teardown for DAO tests.
- Test serialized DTOs against exact JSON when wire compatibility matters.
- Use Ktor `testApplication` with `installHttp()` when production infrastructure is not part of the route under test.

These are observed patterns. The stale notes tests must be reconciled with the chosen ID/ownership model before they can serve as a green baseline again.

## Handoff checklist

1. Record the exact command and exit status.
2. Separate failures caused by the change from known baseline failures.
3. State when tests were not run because an emulator, service, secret, or dependency was unavailable.
4. Run `git diff --check` for documentation/source whitespace errors.
5. Confirm `git status --short` contains only intended files.
