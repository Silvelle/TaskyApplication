# Jetpack Compose conventions

## Scope

This document records Compose patterns that exist in the checkout. It does not treat incomplete note screens or generated template code as conventions.

Compose is enabled through `tasky.android.compose` in:

- `:app`
- `:core:navigation`
- `:designsystem`
- `:feature:note:impl`
- `:feature:auth:impl`

The convention plugin enables Compose, imports the Compose BOM, adds tooling previews, and adds debug tooling. Each module still declares the runtime UI libraries it uses.

## Established examples

### App shell

`MainActivity` demonstrates the app-level shell:

- `enableEdgeToEdge()` before `setContent`.
- `TaskyApplicationTheme` at the root.
- remembered navigation state and navigator.
- Material 3 `Scaffold` with a bottom bar.
- application of `innerPadding` to content.

The shell does not yet host real navigation entries, so do not copy its `SomeScreen` content wiring as a final navigation pattern.

### State-hoisted auth screens

`SignInScreen.kt` and `SignUpScreen.kt`, with reusable controls in `AuthComponents.kt`, demonstrate:

- immutable UI state supplied by the caller;
- event callbacks for field changes, visibility, submit, and navigation actions;
- a screen entry point separated from smaller content/components;
- safe-drawing and IME insets;
- vertical scrolling and a `480.dp` maximum form width;
- focus movement and keyboard actions;
- accessibility roles, error semantics, and icon content descriptions;
- previews for the grounded normal, filled/valid, and error states.

State, validation, and navigation remain with the caller by explicit source comment. Preserve this boundary when modifying these screens.

### ViewModel state

`NotesViewModel` demonstrates Hilt constructor injection, a private mutable `StateFlow`, an exposed read-only state flow, and collection in `viewModelScope`. The corresponding production notes screen is empty and the data path currently does not compile, so this is evidence for state handling only, not a complete screen architecture.

## Component practices observed in the auth screen

- Accept a `Modifier` with a default value at screen/component boundaries.
- Keep form values and events explicit rather than hiding mutable state inside reusable fields.
- Use `BasicTextField` only when custom decoration/semantics are required; the auth field supplies its own label, placeholder, focus border, error message, and password affordance.
- Use Material 3 buttons and icons with explicit enabled/disabled colors.
- Use a minimum `48.dp` touch target for the password visibility control.
- Clear focus before submit and move focus on IME Next.
- Preview meaningful UI states with no-op callbacks.

These patterns are strongly evidenced in one feature, but the repository does not yet establish a shared component API.

## Mixed or unestablished conventions

- Parameter ordering is inconsistent (`modifier` is last in `SignInScreen` and first in `NoteEditorScreen`). Match the nearest complete component; do not perform unrelated reformatting.
- Visibility is mixed: some auth components are public while helpers are internal or private. There is no documented rule for feature-level component exposure.
- Strings in the auth screens are hardcoded while the app has Android string resources. Localization ownership is unresolved.
- The app theme supports dynamic light/dark colors, but the auth screen uses private hardcoded light colors. Dark-theme behavior for auth is unresolved.
- There are no Compose UI test source files despite Compose test dependencies in `:app`.
- No screenshot or golden-test framework is configured.

## Workflow for Compose changes

1. Identify the owning module and confirm it applies the Compose convention plugin.
2. Read the nearest non-empty screen and `docs/DESIGN_SYSTEM.md`.
3. Define or preserve the state/event contract before writing layout code.
4. Reuse `MaterialTheme` or tokens already owned by that screen/module. Auth visual tokens currently live in `:designsystem`, but their light palette is not yet an app-wide theme decision.
5. Handle relevant insets, keyboard behavior, scrolling, focus, enabled/error states, and semantics.
6. Add/update previews for the states affected by the change.
7. Compile the owning module first. Add focused state/ViewModel tests where behavior changes; add Compose UI tests only with explicit scope because no repository pattern exists yet.

Use `$tasky-compose-ui` to apply this workflow during UI implementation or review.

## Focused verification

```bash
./gradlew :designsystem:assembleDebug --console=plain
./gradlew :feature:auth:impl:assembleDebug --console=plain
./gradlew :core:navigation:testDebugUnitTest --console=plain
```

`:app:assembleDebug` is the correct integration check, but it is currently blocked by the Room/data refactor described in `docs/TESTING.md`.
