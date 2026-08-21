# Architecture

## Status of this document

This is a repository-grounded snapshot inspected on 2026-08-20. It describes declared Gradle dependencies and reachable code, and explicitly separates incomplete work from established structure. It does not define a target architecture beyond what the checkout demonstrates.

Verified baseline:

- `./gradlew projects --console=plain` succeeds and reports 18 included leaf modules plus the root/group projects and included `build-logic` build.
- Android convention plugins target Java 17, `compileSdk = 37`, and `minSdk = 28`; the application convention sets `targetSdk = 36`.
- `:shared:api`, `:server:auth`, and `:server:app` use Kotlin/JVM conventions with Java 17.

Current build health is mixed. See `docs/TESTING.md` for verified commands and known blockers.

## Declared module graph

```mermaid
flowchart LR
    app[":app"] --> data[":core:data"]
    app --> noteApi[":feature:note:api"]
    app --> noteImpl[":feature:note:impl"]
    app --> navigation[":core:navigation"]

    authImpl[":feature:auth:impl"] --> designSystem[":designsystem"]

    noteImpl --> data
    noteImpl --> domain[":core:domain"]
    noteImpl --> model[":core:model"]
    noteImpl --> noteApi
    noteImpl --> navigation

    domain --> data
    domain --> model
    data --> database[":core:database"]
    data --> model

    serverApp[":server:app"] --> sharedApi[":shared:api"]
    serverApp --> serverAuth[":server:auth"]
    serverPersistence[":server:presistence"] --> serverAuth
```

Only project-to-project dependencies declared in module build files are shown. External library edges are omitted.

## Android runtime path

### Application shell

- `:app` owns the APK, `TaskyApplication`, `MainActivity`, the app theme, top-level destination metadata, and the bottom navigation bar.
- `TaskyApplication` is the Hilt application root.
- `MainActivity` is an `@AndroidEntryPoint`, enables edge-to-edge drawing, installs `TaskyApplicationTheme`, creates `NavigationState`/`Navigator`, and renders a Material 3 `Scaffold`.
- The current scaffold content is always `SomeScreen`. Although selected top-level navigation state changes, no `NavDisplay` or entry provider is connected to the activity.

Result: top-level state management exists, but destination rendering is incomplete.

### Navigation

- `:core:navigation` owns the generic `NavigationState`, per-top-level `NavBackStack`s, entry decoration, and `Navigator` operations.
- App-owned top-level keys live in `:app`; note keys (`Notes`, `NoteDetail`) live in `:feature:note:api`.
- `:feature:note:impl` contains a `noteEntry` extension for `NoteDetail`, but no production call site registers it.
- `NavigatorTest` exercises top-level switching, nested note navigation, back behavior, deduplication, and stack invariants.

### Notes data path

The intended, partially implemented path visible in code is:

`NotesViewModel -> GetNotesUseCase/NotesRepository -> NotesRepositoryImpl -> NoteDao -> Room`

- `:feature:note:impl` owns `NotesViewModel` and note/editor presentation types.
- `:core:domain` owns `GetNotesUseCase`. It currently exposes `:core:data` as an `api` dependency.
- `:core:data` owns `NotesRepository`, its Room-backed implementation, mapping, JSON conversion, and the Hilt binding.
- `:core:database` owns Room entities, DAO, converters, database construction, and DAO provisioning.
- `:core:model` owns `Note`, `NoteDocument`, rich-text ranges, and `User`.

Current inconsistencies mean this path does not compile end-to-end: the note ID/owner model is mid-transition, the Room entity declares conflicting primary-key metadata, and mappers/tests still mix old and new shapes.

### Android modules not wired into the APK

- `:feature:auth:impl` contains complete, previewed Compose sign-in and sign-up screens, but `:app` does not depend on or navigate to them.
- `:designsystem` owns the reusable light auth colors, typography, spacing, control sizes, stroke, and control shape currently consumed by `:feature:auth:impl`. It is not wired as the app's `MaterialTheme`.
- `:feature:auth:api`, `:feature:feature:api`, `:app:sync`, and much of `:core:network` are scaffolded and have no app runtime call sites.
- `shared/presistence` exists on disk but is not included by `settings.gradle.kts`.

Do not assume these modules define stable boundaries until they are wired or the user confirms their intended role.

## Backend runtime path

- `:server:app` is a Kotlin/JVM application using Ktor Netty `EngineMain`.
- `application.conf` points to `Application.module`, which loads typed auth settings and then installs HTTP behavior.
- `installHttp()` installs JSON serialization, request IDs/logging, status pages, and the `/health` route.
- `:shared:api` contains kotlinx-serialized auth and error DTOs intended as the wire contract.
- `:server:auth` contains authentication/store contracts, token models, and refresh-token generation. `AuthService.refresh` is incomplete.
- `:server:presistence` depends on `:server:auth` and contains PostgreSQL migrations, but it has no persistence implementation or database libraries in the current checkout.
- `:server:app` does not currently depend on `:server:presistence`, so the migrations are not part of the running server path.

Only `/health` is registered. Google verification, access-token issuance, challenge/login/refresh routes, and PostgreSQL initialization are incomplete.

## Build logic and dependency management

- `build-logic` is an included build that defines additive `tasky.*` convention plugins for Android application/library, Compose, Room, Hilt, and Kotlin/JVM application/library modules.
- Versions and aliases are centralized in `gradle/libs.versions.toml`.
- Repository resolution uses Google and Maven Central and rejects per-project repositories.
- The build requires JDK 17 or newer.
- Some scaffold modules still use raw `com.android.library`, Java 11 compile options, and direct dependency sets. This is observed legacy/scaffold state, not a second endorsed convention.

## Persistence surfaces

### Android

- Room database name: `tasky_database`.
- Schema export is enabled at version 1, with checked-in JSON schema files under `core/database/schemas`.
- `NoteDocumentJson` uses tolerant decoding with a plain-text fallback.

### Server

- `compose.yaml` defines only a local PostgreSQL 18 service, named volume, and health check.
- SQL migrations `V1`-`V3` define users/identities/sessions/refresh tokens, optional credential/OAuth tables, and Google login challenges.
- No current Gradle dependency or source code applies those migrations. Their deployment/runtime status is uncertain.

## Explicit uncertainties and incomplete areas

- Whether `:core:domain -> :core:data` is the intended long-term direction or a temporary shortcut.
- Whether string note IDs plus `ownerId` fully replace the older numeric ID model.
- Whether `UserEntity` should join the Room database; it is not currently listed as an entity.
- Whether the light visual tokens in `:designsystem` should replace or coexist with the app's default dynamic Material theme.
- Whether `shared/presistence`, `feature:feature:api`, and `app:sync` should remain, be renamed, or be removed.
- How server persistence will be initialized and connected to `:server:app`.
- Which navigation host should compose app and feature entry providers.

Resolve these through code evidence or an explicit user decision before encoding them as rules.
