# Wear UI Patterns — Branching Rule Schema (Distilled from Production Apps)

Patterns from Google Wear OS samples, AndroidX, SimpleWear, Pocket Casts, Tasks.org, compose-wear-kit, WaterReminder and waterlogged. See [attributions](../../../THIRD_PARTY_NOTICES.md).

**How to load:** this file is a tree, not a checklist. Level 0 is mandatory (already enforced by SKILL.md Steps 1–4). Load **only the Level 1 branches that match the screen being built**; open a Level 2 detail only when that component is actually used. Never apply the whole tree to one screen.

**API gate:** every API below is `androidx.wear.compose.material3.*` / `androidx.wear.compose.foundation.*` unless marked **⚠ PATTERN-ONLY**. PATTERN-ONLY items come from third-party libraries (Horologist, compose-wear-kit, MaterialKolor) or app-private helpers — they are forbidden imports; reproduce the *pattern* with allowed APIs, never the dependency.

---

## Level 0 — Screen structure

Follow the [Wear OS workflow](../SKILL.md). For scrolling lists, adapt the [Kotlin template](wear-m3-screen-skeleton.kt). Keep fixed dials independent of the list layout.

`AppScaffold` (owns `TimeText`) → `ScreenScaffold(scrollState, edgeButton)` → `TransformingLazyColumn(state, contentPadding = scaffold's contentPadding)` with `SurfaceTransformation(rememberTransformationSpec())` + `Modifier.transformedHeight(this, transformationSpec)` on **every** item.

---

## L1-A · Settings / Toggle Screens

*Sources: `wear-m3-catalog` SelectionButtons.kt (upstream samples), SimpleWear TimedActionUi.kt / TimedActionSetupUi.kt.*

- Component by interaction semantics:
  - `SwitchButton` — setting takes effect **immediately**.
  - `CheckboxButton` — **any number** of options may be chosen.
  - `RadioButton` — **exactly one** option may be chosen.
- Row structure: `label = { Text(...) }` always; `secondaryLabel` for context; `Modifier.fillMaxWidth()`; inside a `TransformingLazyColumn` add `transformedHeight` + `SurfaceTransformation`.
- State: hoist to ViewModel; `checked` / `selected` driven directly by model state; update via `onCheckedChange` (switch/checkbox) or `onSelect` (radio).
- **L2 · Split variants:** `SplitSwitchButton`, `SplitCheckboxButton`, `SplitRadioButton` give **two tap targets** — the toggle selects, the label area opens a detail screen. Use when a setting both toggles and has sub-configuration.

## L1-B · Lists / Feeds / Cards

*Sources: upstream ListHeaderSample.kt / CardSample.kt, WearSpeakerSample, Tasks.org lists.*

- `ListHeader` for sections — centered, with `SurfaceTransformation` + `transformedHeight`.
- `TitleCard` — primary content item; slots: `title`, `subtitle`, `time`. `AppCard` — app-style entry; slots: `appName`, `appImage`, `title`, `time`.
- **Transform everything:** every row (header, card, button) participates in edge scaling via `Modifier.transformedHeight(this, transformationSpec)` and `transformation = SurfaceTransformation(transformationSpec)`.
- `contentPadding` comes from `ScreenScaffold` — never hand-roll bezel padding.
- **L2 · Item text:** `maxLines = 2`, `overflow = TextOverflow.Ellipsis` (SKILL.md Step 4). Use `Modifier.animateItem()` on rows for insert/remove animations.

## L1-C · Media Player

*Sources: SimpleWear MediaPlayerUi.kt (M3-native parts), Pocket Casts player. **⚠ Upstream player layouts (`AnimatedMediaControlButtons`, `AmbientMediaControlButtons`, `SettingsButtonsLayout`, `ButtonGroupLayoutDefaults.getSideButtonsPadding`, `volumeRotaryBehavior`) are Horologist — PATTERN-ONLY. Reproduce with the M3 APIs below.***

- Transport row: prev / play-pause / next as `IconButton`s; the play-pause is the primary control — `FilledIconButton`. Size via `IconButtonDefaults` + `Modifier.touchTargetAwareSize(...)`.
- Secondary control rows: `ButtonGroup` with `ButtonGroupDefaults.fullWidthPaddings()`, items as `FilledIconButton` / `IconButton`.
- Play/pause state: bind icon and `enabled` to the playback state (`playing`, `playPauseButtonEnabled`); callbacks `onPlayButtonClick` / `onPauseButtonClick`, skip via `onSeekToPreviousButtonClick` / `onSeekToNextButtonClick`.
- **L2 · Rotary volume/seek:** `Modifier.rotaryScrollable(RotaryScrollableDefaults.behavior(...), focusRequester)` (`androidx.wear.compose.foundation.rotary`); map detents to volume steps with a custom `RotaryScrollableBehavior`. Request focus when the player screen gains focus.
- **L2 · Track info & artwork:** title/artist with marquee/auto-scroll for long text; artwork bitmap as immersive background — **hidden in ambient**.
- **L2 · Ambient player:** static minimal controls only; no artwork, no animations, no rotary polling (SKILL.md Step 5: `EffectTier.OFF`).

## L1-D · Primary Action & Confirmation

*Sources: upstream EdgeButtonSample.kt, OneHandedGestureSamples.kt, AlertDialog samples.*

- `EdgeButton` lives **only** in `ScreenScaffold(edgeButton = { ... })`. Reveal is scroll-driven: collapsed at resting top, becomes visible/interactive as the list scrolls. Sizes via `EdgeButtonSize`.
- Confirmation: `AlertDialogContent` arranges its primary action through the `edgeButton` slot; confirmation overlays animate children in from `alpha = 0`.
- **L2 · One-handed gesture** (`androidx.wear.compose.material3.onehandedgesture`): apply `Modifier.oneHandedGesture(gestureConfiguration, interactionSource, onGestureLabel, onGestureAvailable, onGesture)` to the `EdgeButton` **only when `!scrollState.canScrollForward`** (button fully visible); configuration via `rememberOneHandedGestureConfiguration(action = OneHandedGestureAction.Primary, priority = OneHandedGesturePriority.Clickable)`, feedback via `OneHandedGestureClickIndicator` / `OneHandedGestureClickIndicatorState`. Scroll-side variant: `OneHandedGesturePriority.Scrollable` + `OneHandedGestureScrollIndicator`.

## L1-E · Number / Time / Date Selection

*Sources: upstream PickerSample.kt / PickerGroupSample.kt / TimePickerSample.kt / DatePickerSample.kt, compose-wear-kit RotaryList.kt.*

- Prefer high-level components over hand-rolled wheels:
  - `TimePicker` with `TimePickerType.HoursMinutesAmPm12H`, `HoursMinutes24H`, `HoursMinutesSeconds24H`, or `MinutesSeconds`.
  - `DatePicker` with `DatePickerType` (supports validity bounds, e.g. future-only).
- Single wheel: `Picker` + `rememberPickerState(initialNumberOfOptions = n)`; render values in the `option` lambda from `optionIndex` (e.g. `"%02d".format(optionIndex)`).
- Multi-column (hours/minutes): `PickerGroup(selectedPickerState = ...)` with `PickerGroupItem`s; `autoCenter = true` centers the active column.
- Small fixed option sets: a `RadioButton` list in `TransformingLazyColumn` is a valid, simpler alternative.
- **L2 · Rotary snapping:** `RotaryScrollableDefaults.snapBehavior(...)` moves one item per detent and settles it centered. **⚠ PATTERN-ONLY:** compose-wear-kit `RotaryList` / `RotaryMode.Snap` / `Modifier.rotarySteps` / `rememberRotaryStepAccumulator(stepPixels = 48f)` — the underlying androidx primitive is `rotaryScrollable` + `RotaryScrollableDefaults`.

## L1-F · SwipeToReveal (Secondary Item Actions)

*Sources: upstream SwipeToRevealSample.kt, wear-m3-catalog SwipeToReveal.kt.*

- Slots: `primaryAction = { PrimaryActionButton(...) }`, `secondaryAction = { SecondaryActionButton(...) }`; trailing lambda is the visible content (`TitleCard`, `Button`, …). Primary tap on the content stays intact.
- Undo: pass `undoPrimaryAction = { UndoActionButton(...) }` to let users revert a destructive primary action.
- Taller primary action: `Modifier.height(SwipeToRevealDefaults.LargeActionButtonHeight)`.
- **L2 · List integration:** `rememberRevealState()` **per item**; `LaunchedEffect(scrollState.isScrollInProgress)` → `revealState.animateTo(RevealValue.Covered)` when scrolling starts, so revealed items never stay open mid-scroll. Apply `transformedHeight` + `Modifier.animateItem()` on the `SwipeToReveal` itself.
- **L2 · Accessibility:** expose both actions via `Modifier.semantics { customActions = listOf(...) }` on the content — swipe is not discoverable by TalkBack otherwise.

## L1-G · Text Input

*Sources: Tasks.org TaskEditScreen.kt, Pocket Casts LoginWithEmailScreen.kt.*

- Never `TextField` / `OutlinedTextField`. Launch system input from a `FilledTonalButton`.
- Intent: `RemoteInputIntentHelper.createActionRemoteInputIntent()`; launch via `registerForActivityResult` launcher.
- Configure: `RemoteInput.Builder(key)` + `wearableExtender` — `setEmojisAllowed(false)` when emojis are irrelevant, `setInputActionType(EditorInfo.IME_ACTION_DONE)` for single-line commit. Voice input is offered by the system UI automatically.
- Result: `RemoteInput.getResultsFromIntent(data)` → `Bundle` → string by key.
- For bounded values (amounts, durations, replies) prefer a **preset selection screen** (L1-H) over free text.

## L1-H · Glanceable Single-Purpose Screens

*Sources: waterlogged EditPresetScreen.kt, WaterReminder intake screens.*

- One task per screen. Hero value top-center (`displayLarge` token), e.g. `"$value $unit"` — immediately legible, no explanatory paragraphs.
- Quick actions: compact buttons in a `Row` — `ButtonDefaults.ExtraSmallButtonSize` / `IconButtonDefaults.ExtraSmallButtonSize` (e.g. preset increments, confirm icon).
- Keep interaction grids flat (`Row` inside a list item); no nested cards, no dashboards (SKILL.md Step 4 minimalism gate).

## L1-I · Curved Text & Circular Progress (Dial Instrumentation)

*Sources: compose-wear-kit CurvedLabel.kt / ProgressRing / SegmentedRing / DialTicks / DialLabels. **⚠ All PATTERN-ONLY (third-party library) — reimplement with `Canvas`/`drawArc`/text-on-path, or route through the plugin's `wearos` / `agsl-materials` skills + `EffectsPolicy`.***

- Curved labels: top bezel text runs clockwise; bottom bezel text runs counter-clockwise so it stays upright. Pill `background` for legibility; `inset` so labels never overlap rings; cap the arc (`maxSweepDegrees`) so text never wraps too far.
- Continuous progress: edge-hugging arc with configurable `startAngle` / `sweepAngle` (open arcs allowed) — `Canvas` + `drawArc`.
- Discrete progress: segmented ring with per-segment fills; keep gaps constant in `dp` regardless of radius.
- Dial faces: ticks + labels with highlighting at cardinal positions (12/3/6/9). Any shader-driven dial FX goes through `EffectsPolicy` / `EffectTier` — never inline `RuntimeShader`.

## L1-J · TimeText & Ambient / AOD

*Sources: upstream ScaffoldSample.kt / ScrollAwaySample.kt / OneHandedGestureSamples.kt, SimpleWear AmbientMode.kt.*

- `TimeText` is owned by `AppScaffold` (survives screen transitions, swipe-to-dismiss). `ScreenScaffold` auto-manages its scroll-away; manual control: `Modifier.scrollAway(scrollInfoProvider)`.
- Ambient detection: `LocalAmbientModeManager.current?.currentAmbientMode is AmbientMode.Ambient` (`androidx.wear.compose.foundation`; manager via `rememberAmbientModeManager()`).
- **L2 · Burn-in protection (pattern from SimpleWear's app-private `Modifier.ambientMode` — ⚠ PATTERN-ONLY helper, pattern is universal):** periodically shift content a few px via `graphicsLayer`; keep critical content ≥ 10 px from the screen edge so shifts never clip it; desaturate/dim colors in ambient.
- Hard gate (SKILL.md Step 5): ambient ⇒ `EffectTier.OFF`, zero sensors/shaders/continuous animations, static high-contrast numerals on `#000000`, OPR < 15%.

## L1-K · Theme, Color & Typography

*Sources: ComposeStarter WearAppTheme.kt, SimpleWear Theme.kt, upstream DynamicColorSchemeSample.kt, wear-m3-catalog CatalogThemes.kt.*

- `MaterialTheme(colorScheme = ..., typography = ..., motionScheme = ...)` — the **Wear M3** overload.
- Dynamic color: `dynamicColorScheme(LocalContext.current) ?: ColorScheme()` — nullable on older devices; always provide the static fallback (ComposeStarter/SimpleWear pattern).
- **Pure black wins:** even with a dynamic scheme, force `background = Color.Black` (copy the scheme with a black background) — OLED battery + bezel fusion (SKILL.md Step 4).
- Typography: pass a Wear `Typography` instance; use tokens only (`displayLarge` / `titleMedium` / `bodyLarge` / `bodyMedium` / `labelSmall`).
- **⚠ PATTERN-ONLY:** catalog's seed-color theming uses MaterialKolor (`rememberDynamicColorScheme(seedColor, isDark = true, isAmoled = true)`, `.toWearMaterialColors()`) — third-party; the androidx-native equivalent is `dynamicColorScheme` + a custom `ColorScheme`.

---

## Verify before adapting

Check the [Wear OS samples](https://github.com/android/wear-os-samples) and the project’s pinned Compose APIs. Verify the selected pattern with the target module’s Kotlin compile task. Respect upstream licenses and remove unrelated app logic.
