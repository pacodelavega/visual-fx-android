# Wear Compose Material 3 (Expressive) — Component Mapping & Forbidden API

Complete mapping from mobile / Wear M2.5 patterns to the Wear M3 Expressive stack.
All components below live in `androidx.wear.compose.material3` unless noted.

## Forbidden Imports (hard gate)

```text
androidx.compose.material3.*          // phone Material 3
androidx.compose.material.*           // phone Material 2
androidx.wear.compose.material.*      // Wear M2.5 (deprecated)
com.google.android.horologist.*       // Horologist (M2.5-era helpers)
```

## Forbidden Components & Patterns

| Forbidden | Why | Wear M3 replacement |
| :--- | :--- | :--- |
| `Scaffold` (mobile) | Phone chrome, no round-screen awareness | `AppScaffold` + `ScreenScaffold` |
| `TopAppBar`, `BottomAppBar`, `NavigationBar`, `TabRow` | Mobile navigation chrome | `ListHeader` sections, `EdgeButton`, horizontal pager only when truly needed |
| `LazyColumn` | No round-edge scaling | `TransformingLazyColumn` (`androidx.wear.compose.foundation.lazy`) |
| `ScalingLazyColumn`, `PositionIndicator` (M2.5) | Deprecated | `TransformingLazyColumn` + `ScreenScaffold` (auto `ScrollIndicator`) |
| `Chip`, `ToggleChip` (M2.5) | Deprecated | `Button`, `FilledTonalButton`, `SwitchButton`, `CheckboxButton`, `RadioButton` |
| `DropdownMenu` | Web/mobile trope, unusable on a dial | `Picker` or a `RadioButton` list screen |
| `TextField`, `OutlinedTextField` | No keyboard ergonomics on watch | `FilledTonalButton` launching `RemoteInput`, or preset selection screen |
| Floating action buttons | Overlaps round content | `ScreenScaffold(edgeButton = { EdgeButton(...) })` |
| Hardcoded `fontSize = ...sp` | Breaks typography invariant | `MaterialTheme.typography` tokens |
| Light/white backgrounds | OLED drain, bezel clash | Pure black `MaterialTheme.colorScheme.background` |

## Positive Mapping

| Need | Component | Notes |
| :--- | :--- | :--- |
| Root layout (per Activity) | `AppScaffold` | Owns global `TimeText`; exactly one per Activity |
| Screen layout | `ScreenScaffold` | Pass `scrollState` for auto `ScrollIndicator`; `edgeButton` slot for the primary action |
| Primary bottom action | `EdgeButton` | Sizes via `EdgeButtonSize`; sits in the `ScreenScaffold` edge slot |
| Scrollable list | `TransformingLazyColumn` | `rememberTransformingLazyColumnState()` + `rememberResponsiveColumnPadding()` + `SurfaceTransformation(rememberTransformationSpec())` |
| Section header | `ListHeader` | Centered, `titleMedium`-class token |
| Standard action / list item | `Button`, `FilledTonalButton` | ≥ 48.dp target, 52.dp height preferred |
| On/off setting | `SwitchButton` | Label + secondary label, whole row tappable |
| Multi-select setting | `CheckboxButton` | Whole row tappable |
| Single-choice setting | `RadioButton` | One per option inside `TransformingLazyColumn` |
| Number / time selection | `Picker` | Rotary-friendly; pair with RSB focus handling |
| Text input | `RemoteInput` | Launch from a `FilledTonalButton`; voice / system keyboard; or offer presets |
| Content card | `TitleCard`, `AppCard` | Max 2 lines of text, single tap target |
| Secondary item actions | `SwipeToReveal` | Reveal actions on swipe; keep primary tap intact |
| Hero number / timer | `Text` with `displayLarge` | Typography token, never hardcoded sp |
| Time display | `TimeText` | Managed by `AppScaffold`; do not hand-roll |

## Typography Tokens

| Role | Token |
| :--- | :--- |
| Hero numbers, timers, dial readouts | `displayLarge` |
| Screen / section headers | `titleMedium` |
| Primary content | `bodyLarge` / `bodyMedium` |
| Captions, secondary labels | `labelSmall` |

## Round-Screen Ergonomics

- Touch targets ≥ `48.dp × 48.dp`; buttons prefer `52.dp` height.
- Headers: `TextAlign.Center`. List items: `maxLines = 2`, `overflow = TextOverflow.Ellipsis`.
- ≤ 40 mm dials: primary domain content only — no redundant text, secondary timers, countdown labels, or status restatements.
- Previews: `@WearPreviewDevices` on every UI file on the smallest supported round viewport and a larger one at their actual densities.
