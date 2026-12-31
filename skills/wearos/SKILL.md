---
name: wearos
description: >-
  Design, build and visually review round Wear OS screens with Wear Compose Material 3 Expressive.
  Use for settings, lists, pickers, cards, media controls, dials, rotary input, haptics, AGSL
  bezel effects, ambient behavior and screenshot review. Exclude phone-only UI.
---

# Wear OS UI and dial effects

Follow the project’s approved layout, typeface and time visibility. For reviews, report findings without changing the product. For concepts, inspect rendered mockups and identify unverified device behavior. Implement changes only in the Wear OS module. Preserve SDK, Kotlin, AGP, Gradle and dependency versions unless the user approves changes.

## 1. Analyze the task

- Read the project UI specification and inspect the current screen, code and available captures. Identify the build and state each capture represents. Keep historical examples separate from current evidence.
- Identify the primary reading, primary action and essential secondary actions. Remove redundant labels and competing controls from proposals. Preserve required functionality.
- List affected states, transitions, gestures and accessibility actions. Verify the supported devices, API levels, locales and rendering tools.

## 2. Plan the composition

- Use the smallest supported round display first. Verify resolution, density, font scale and insets. Case diameter alone cannot determine layout dimensions.
- Check usable width at each row's top and bottom. For safe radius r and vertical offset y from center, width = 2 * sqrt(r² - y²). Reserve space for system time, gesture zones, indicators and the touch bezel.
- Align primary content on a common axis. Check optical centering of asymmetric icons. Size touch targets independently of glyphs. Prevent competing targets from overlapping.
- Reserve stable bounds for dynamic text, units and controls. Use tabular digits where appropriate. Test the widest values and translations. Keep baselines and targets fixed during state changes.

## 3. Search and inspect visual references

- Before selecting or revising a design, search for official Wear OS Material 3 examples and comparable shipping watch apps. Include vendor screenshots, product galleries or demo frames for the same task.
- Open and inspect the actual visuals. Search snippets and feature lists cannot establish layout. Prefer round displays and comparable states. Use other platforms for comparison only.
- Compare hierarchy, spacing, control density, contrast, gesture cues and motion. Identify what transfers to the target display and what conflicts with the approved design. Preserve product identity.
- Cite inspected sources in the discussion. Separate platform requirements from design choices. If external search is unavailable, inspect supplied or local references and state the gap. Never claim unseen visuals as evidence.

## 4. Build the screen with Wear Compose Material 3

- Follow the [Wear OS rules](../../rules/wearos.md) and [component guide](references/component-mapping.md). Use `androidx.wear.compose.material3` and `androidx.wear.compose.foundation`. Exclude mobile Material components, Wear Material 2.5 and Horologist.
- Read the relevant [screen patterns](references/wear-ui-patterns.md) for lists, settings, media, confirmation, selection, text input or dial layouts. Preserve fixed layouts for dials.
- For lists, adapt the [Kotlin screen template](references/wear-m3-screen-skeleton.kt). Keep one `AppScaffold` per activity. Pass the `TransformingLazyColumn` state to `ScreenScaffold` for the scroll indicator. Use responsive content padding and surface transformations. Put a bottom action in the `edgeButton` slot when needed.
- Use `SwitchButton`, `CheckboxButton` or `RadioButton` for settings, `Picker` for values, and `SwipeToReveal` for secondary actions. Use one tap target per card. Route text entry through system input.
- Use `MaterialTheme.typography` tokens. Center headers, limit list labels to two lines and ellipsize when appropriate. Keep touch targets at least 48 dp square and prefer 52 dp button height.

## 5. Handle input and optional effects

- Use standard vector icons, keep one dominant action and avoid nested controls.
- Design for the circular viewport. Use true black (#000000) at OLED edges. Center radial marks, highlights and sweeps on the dial. Keep idle surfaces quiet and content readable without effects.
- Preserve native Back and system gestures. Route rotary events to the focused control. Provide equivalent touch input and localized accessibility labels.
- For rotary, motion or ambient effects, read [dial effects](references/dial-effects.md) and [rotary and ambient patterns](references/wear-rotary-ambient.md). Adapt examples to available APIs. Use discrete haptic detents where appropriate. Run tilt sensors only in short interactive bursts. Stop idle animation and release listeners on exit.
- In ambient mode, set [the effects policy](../agsl-fx-architecture/references/effects-policy.kt) to `EffectTier.OFF`. Disable motion sensors, shaders, gradients and continuous animation. Use sparse high-contrast shapes on black. Target less than 15% lit pixels.
- Gate AGSL RuntimeShader on API 33+. Provide a Compose Canvas or Brush fallback on older supported versions. Keep feedback synchronized with domain events.

## 6. Verify implementation and visual quality

- For code changes, check imports and compile the Wear module against its pinned APIs. Add `@WearPreviewDevices` for new screens. Check the smallest supported round display and a larger one at their actual densities.
- For shaders, run the [AGSL audit](../agsl-materials/scripts/audit_agsl.py) against the app sources, verify the fallback and test ambient shutdown.
- Render every affected screen and relevant state. For implementation work, capture the actual app on a round emulator or device. Verify the build, viewport and state before judging it.
- Inspect captures visually at watch scale and magnified. Include minimum and maximum values, long translations, increased font scale, scrolling boundaries, active and idle states, and ambient mode where supported.
- Compare adjacent states and inspect motion at start, peak and end. Check hierarchy, legibility, clipping, overlap, alignment, unwanted movement and bezel clearance. Verify touch bounds and input behavior separately.
- Fix defects within scope, render again and inspect the corrected states. Repeat until they pass. For review-only tasks, identify defects and required retests.
- Report inspected screens, device profiles, evidence and remaining gaps. Builds and automated tests alone cannot establish visual acceptance. If rendering or inspection is blocked, mark visual verification incomplete.
