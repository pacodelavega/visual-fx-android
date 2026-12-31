---
trigger: glob
globs: "**/*.kt"
description: Compiled Wear OS UI rules — physical-metaphor minimalism policy plus the Wear Compose Material 3 (Expressive) design system. Apply only inside Wear OS modules and smartwatch UI.
---

# Wear OS UI — Compiled Rules (Physical Metaphor + Material 3 Expressive)

Use the [wearos skill](../skills/wearos/SKILL.md) for screen design, Wear Compose implementation, dial effects and visual review. Apply the [effects rules](visual-fx-guardrails.md) when working with shaders, sensors or haptics.

## 0. Scope Guard & Toolchain

- Apply these rules **only** inside an actual Wear OS module (`androidx.wear.compose`). Never create or connect a Wear OS module inside a phone-only repository.
- Keep the toolchain frozen: never silently bump `minSdk`, `targetSdk`, `compileSdk`, AGP, Kotlin, or Gradle versions, and never introduce `alpha`/`beta`/`milestone`/`rc` library versions unless the user explicitly asks.

## 1. Physical Metaphor & Strict Minimalism (Global Policy)

- **Strict minimalism on round dials ≤ 40 mm across all screens**: eliminate redundant explanatory text, secondary timers, countdown labels, and system status restatements. Display only primary domain content and required interactive directions.
- **Reject web defaults across all views**: no nested cards, dropdown menus, floating chips, dashboard grids, hard rectangular boxes, or full-bleed bright backgrounds. Adhere strictly to the physical metaphor of the domain — mechanical dial instrumentation, watch complications.
- **Universal typography invariant**: strictly observe the designated typographic hierarchy across all Wear OS views. Never mix arbitrary font families or ad-hoc weights.
- **True-black bezel fusion**: fade outer circular edges into `#000000` so the OLED display dissolves into the physical watch case.

## 2. Forbidden Patterns & Imports

- **NEVER** import `androidx.compose.material3.*`, `androidx.compose.material.*`, `androidx.wear.compose.material.*` (M2.5), or `com.google.android.horologist.*`.
- **NEVER** use mobile/web UI patterns: `DropdownMenu`, `TopAppBar`, `BottomAppBar`, `NavigationBar`, `TabRow`, `OutlinedTextField`, `TextField`, `LazyColumn`, or mobile `Scaffold`.
- **NEVER** use deprecated Wear M2.5 components: `Chip`, `ToggleChip`, `PositionIndicator`, `ScalingLazyColumn`.
- **NEVER** hardcode font sizes (`fontSize = ...sp`) or light/white backgrounds.

## 3. Mandatory Wear Compose Material 3 Stack

- **Root layout:** single `AppScaffold` per Activity (manages global `TimeText`).
- **Screen layout:** `ScreenScaffold` for each screen (automatically manages `ScrollIndicator` and bottom `EdgeButton`).
- **Scrollable lists:** always `TransformingLazyColumn` (`androidx.wear.compose.foundation.lazy`) with `rememberTransformingLazyColumnState()` and `SurfaceTransformation(spec)` for round-screen edge scaling and padding.
- **Primary bottom action:** place primary actions inside `ScreenScaffold(edgeButton = { EdgeButton(...) })` instead of floating buttons.

## 4. Component Mapping (M3 Expressive)

| Need | Wear M3 component |
| :--- | :--- |
| Standard action / list item | `Button` or `FilledTonalButton` |
| Toggles & settings | `SwitchButton`, `CheckboxButton`, `RadioButton` |
| Dropdowns / selects | `Picker` (numbers/time) or a list of `RadioButton` items inside `TransformingLazyColumn` |
| Text input | `FilledTonalButton` launching `RemoteInput` (voice/system keyboard) or a preset selection screen |
| Cards | `TitleCard` or `AppCard` (max 2 lines of text, single tap target) |
| Item actions | `SwipeToReveal` for secondary list item actions |

## 5. Typography, Colors & Round-Screen Ergonomics

- **Typography:** strictly `MaterialTheme.typography` tokens — `displayLarge` for hero numbers/timers, `titleMedium` for headers, `bodyLarge`/`bodyMedium` for content, `labelSmall` for captions.
- **Theme:** pure black background (`Color.Black` / `MaterialTheme.colorScheme.background`) for OLED battery efficiency and bezel blending.
- **Touch targets:** minimum `48.dp × 48.dp` (`52.dp` height preferred for buttons).
- **Text clipping prevention:** center-align screen headers (`TextAlign.Center`); enforce `maxLines = 2, overflow = TextOverflow.Ellipsis` on list items.

## 6. Ambient / Always-On Display Discipline

- In Ambient / AOD / Doze (`isAmbient == true`, `Display.STATE_DOZE`, `Display.STATE_DOZE_SUSPEND`, `!powerManager.isInteractive`): stop all shaders, sensors, and continuous animations immediately; `EffectTier` collapses to `OFF`.
- Render minimalist high-contrast outlines/numerals on `#000000` with low On-Pixel Ratio (OPR < 15%) to protect OLED from burn-in.
- Drive effects from rotary/gesture bursts, never continuous 60 fps idle loops.

## 7. Verification & Tooling

- Add `@WearPreviewDevices` (`androidx.wear.compose.ui.tooling.preview`) to every new UI file to validate both the smallest supported round viewport and a larger one at their actual densities.
- Run `./gradlew compileDebugKotlin` after UI changes to verify exact Wear M3 API signatures.
- Run `skills/agsl-materials/scripts/audit_agsl.py` before finishing any shader/FX work.
- Follow the branching pattern digest in `skills/wearos/references/wear-ui-patterns.md` (distilled from production Wear OS apps) instead of inventing mobile-style layouts; deeper levels are optional detail.
