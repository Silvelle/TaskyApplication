# Design system snapshot

## Current state

The checkout has a dedicated `:designsystem` Android library, but still has no single repository-wide theme. It contains two distinct visual sources:

1. the app-owned Material 3 theme generated from purple/pink seed values, with dynamic color enabled by default on Android 12+;
2. reusable, light-only visual tokens grounded from the selected auth screens and owned by `:designsystem`.

`:feature:auth:impl` consumes the design-system tokens. The app theme does not depend on `:designsystem`, and no code establishes that the auth palette should replace the dynamic Material theme.

## App Material theme

Owned by `app/src/main/java/com/example/taskyapplication/presentation/ui/theme`.

- Light primary: `#6650A4`
- Light secondary: `#625B71`
- Light tertiary: `#7D5260`
- Dark primary: `#D0BCFF`
- Dark secondary: `#CCC2DC`
- Dark tertiary: `#EFB8C8`
- Dynamic color: enabled by default when supported.
- Explicit typography override: `bodyLarge`, default font, normal 16sp with 24sp line height and 0.5sp letter spacing.

All other Material color roles and typography roles use Material defaults unless dynamic color replaces the scheme.

## Grounded auth visual tokens

Owned by the purpose-separated files under `designsystem/src/main/java/com/example/designsystem`.

### Colors

| Role | Value |
| --- | --- |
| App background | `#FBFBFB` |
| Surface | `#FFFFFF` |
| Primary text | `#242424` |
| Secondary text | `#6F6F6B` |
| Placeholder | `#8C8C87` |
| Default border | `#D2D2CC` |
| Divider | `#DEDED8` |
| Primary action | `#1F1F1F` |
| On primary action | `#FFFFFF` |
| Error | `#B3261E` |
| Success | `#2E7D32` |
| Disabled surface | `#E7E7E2` |
| Disabled text | `#8F8F8A` |

Google brand colors are also local to the custom Canvas icon: blue `#4285F4`, green `#34A853`, yellow `#FBBC05`, and red `#EA4335`.

### Spacing and shape

- Spacing scale used: 4, 8, 12, 16, 20, 24, and 32dp.
- Control corner radius: 12dp, exposed through `TaskyShapes.Control`.
- Control stroke: 1dp.
- Touch target: 48dp.
- Button minimum height: 52dp.
- Text field minimum height: 56dp.

The divider row height (20dp), divider thickness (1dp), standard icon size (24dp), Google icon size (20dp), Google brand colors/path geometry, and shared auth content maximum width (480dp) remain feature-local because they are component measurements or their reuse outside auth is unproven.

### Typography

The auth screen uses `FontFamily.SansSerif` (named `Roboto` locally, but no font asset is bundled):

| Role | Weight | Size / line height | Letter spacing |
| --- | --- | --- | --- |
| Title | Medium | 24sp / 32sp | default |
| Body | Normal | 14sp / 20sp | default |
| Action | Medium | 14sp / 20sp | 0.1sp |
| Field label | Medium | 12sp / 16sp | 0.1sp |
| Supporting | Normal | 12sp / 16sp | 0.1sp |

## Existing auth components

- `AuthTextField`
- `AuthPasswordField`
- `AuthPrimaryButton`
- `AuthDivider`
- `AuthGoogleButton`
- `AuthTextAction`

They live together in `feature/auth/impl/src/main/java/com/example/impl/AuthComponents.kt`. Some are public Kotlin declarations, but no other module currently consumes them, so cross-feature component reuse is unverified.

## Icons and imagery

- App bottom navigation uses Material filled/outlined icons.
- Password visibility uses Material outlined icons with content descriptions.
- The Google mark is drawn from path data on a Compose `Canvas`; there is no image asset for it.
- No product illustration, logo system, or custom font assets are present beyond launcher resources.

## Accessibility evidence

- Auth field errors are exposed through Compose semantics and visible supporting text.
- Sign-up success messages remain ordinary accessible supporting text and do not set error semantics.
- Clickable text supplies `Role.Button`.
- Compose expands undersized clickable text touch bounds without changing the grounded text layout.
- Icons with actions have content descriptions.
- The password icon uses a 48dp touch target.
- Enabled and disabled visual states are explicitly represented.

Contrast testing, screen-reader testing, font-scale testing, RTL review, and dark-theme review are not present in the repository and remain unverified.

## Unresolved design decisions

- Whether the app's dynamic Material theme or the auth palette is the product direction.
- Dark-theme behavior for auth.
- Localization/resource ownership for UI copy.
- Whether the auth components themselves should move to `:designsystem`; current cross-feature reuse is unverified.
- Which preview/device matrix and visual regression approach to adopt.

Do not resolve these implicitly during a feature change.
