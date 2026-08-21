---
name: tasky-compose-ui
description: Implement, modify, or review Jetpack Compose UI in TaskyApplication using the owning module, state, theming, accessibility, preview, and verification patterns evidenced by this repository. Use for Compose screens, components, forms, navigation UI, previews, Material styling, UI state wiring, or design-token changes in app, feature/auth/impl, feature/note/impl, or core/navigation. Do not use for XML Views, backend work, Figma-only design tasks, or generic Kotlin changes without a Compose surface.
---

# Tasky Compose UI

Build Compose changes from current repository evidence. Preserve the distinction between the app Material theme, feature-local auth styling, and incomplete note UI.

## Inspect before editing

1. Read the root `AGENTS.md`, `docs/COMPOSE.md`, and `docs/DESIGN_SYSTEM.md` completely.
2. Read the owning module's `build.gradle.kts`, the nearest non-empty production screen, its state/ViewModel, navigation entry, and focused tests.
3. Confirm the screen is reachable. Treat an unused but compilable screen differently from an app-integrated destination.
4. Record uncertainties instead of inferring rules from empty files, generated examples, or names alone.

Use these current reference points:

- App shell/theme: `app/src/main/java/com/example/taskyapplication/presentation/MainActivity.kt` and `presentation/ui/theme/`.
- Complete state-hoisted screens and components: `feature/auth/impl/src/main/java/com/example/impl/SignInScreen.kt`, `SignUpScreen.kt`, and `AuthComponents.kt`.
- Navigation state: `core/navigation/src/main/java/com/example/navigation/`.
- Hilt/Flow state example: `feature/note/impl/src/main/java/com/example/feature/note/impl/presentation/NotesViewModel.kt`.

Do not use the empty `NotesScreen.kt`, empty editor/controller classes, or `SomeScreen` placeholder as component templates.

## Choose the styling source

- Use `MaterialTheme` and `TaskyApplicationTheme` for app-owned surfaces already under the app shell.
- Reuse `TaskyColors`, `TaskyDimensions`, `TaskyShapes`, and `TaskyTypography` from `:designsystem` for the grounded auth visual roles they cover.
- Do not assume the light auth token set replaces the app-owned Material theme. Add a new shared token only when cross-screen reuse is evidenced or explicitly requested.
- Preserve Google brand colors and path geometry when changing unrelated auth layout.
- Do not assume dark-theme behavior for the auth screen; it currently uses hardcoded light colors.

## Define the UI contract

1. Identify state values, loading/enabled/error states, and user events before layout changes.
2. Preserve the auth boundary of immutable caller-owned state plus callbacks; validation remains outside the UI.
3. Match the nearest complete feature for route/ViewModel ownership. The repository does not yet establish one universal screen-wrapper pattern.
4. Avoid hidden mutable business state inside reusable fields or buttons.
5. Keep navigation actions as callbacks unless the owning navigation entry already injects a `Navigator`.

## Build the layout

- Accept a default `Modifier` at a public screen/component boundary; preserve local parameter order unless the task requires an API change.
- Apply safe-drawing, IME, scaffold, or navigation-bar insets at the boundary that owns them. Avoid double-applying insets.
- Make forms scrollable when the keyboard or large font scale can reduce height.
- Preserve focus traversal and IME actions for text input.
- Represent enabled, focused, error, and disabled states visually and semantically.
- Provide content descriptions for actionable icons and roles for text acting as buttons.
- Keep interactive targets at least as large as the existing 48dp auth target unless current component APIs already guarantee it.
- Reuse Material components and existing local components before adding a new abstraction.

## Preview and test states

1. Add or update previews for each materially changed visual state. The auth precedent covers normal, filled/valid, and error at 360x800.
2. Use no-op callbacks and deterministic sample state in previews.
3. Use the owning module's theme where accessible. Record the limitation when a feature preview cannot import the app theme because that would reverse the dependency direction.
4. Add state/ViewModel unit tests when behavior changes. No Compose UI-test convention exists yet, so add UI tests only when requested or clearly required by the task.

## Verify

Run the narrowest owning-module check first:

```bash
./gradlew :feature:auth:impl:assembleDebug --console=plain
./gradlew :core:navigation:testDebugUnitTest --console=plain
```

Choose a different focused module task when the change is elsewhere. Use `:app:assembleDebug` as the integration check only after consulting `docs/TESTING.md`; the inspected checkout has known Room/data blockers.

Finish with `git diff --check` and report exact commands, pass/fail status, baseline failures, and unrun device/visual checks.
