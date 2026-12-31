---
name: android-ui
description: >-
  Design, implement and review Android phone, tablet and foldable screens with Jetpack
  Compose and Material 3 Expressive. Use for adaptive layouts, navigation, typography,
  forms, lists, theming, accessibility, motion and screenshot review. Exclude watch-only UI.
---

# Android UI

Identify the target module and task. For a review, report findings with locations and evidence. For a concept, show a rendered proposal. For implementation, integrate the screen and verify the actual app. Route round watches to [wearos](../wearos/SKILL.md). In companion apps, treat phone and watch layouts independently.

## Inspect the app

- Read the project design spec, theme, version catalog, navigation graph and neighboring screens. Preserve approved typography, headings, brand colors and user flows.
- Check the resolved Compose and Material versions, supported APIs and available adaptive libraries. Keep the existing toolchain. Check experimental opt-ins before using a new component.
- Identify the user's main task, the primary action, the state owner and the expected Back behavior. For new visuals, inspect official component examples and comparable shipping screens. Explain which details fit this project.

## Design for the window

- Read the relevant sections of [screen patterns](references/screen-patterns.md). Use available window space, posture, insets and text scale. Keep selection, focus and scroll position stable across resize and rotation.
- Establish hierarchy with the project’s color roles, type scale, spacing and shape families. Use expressive emphasis for a meaningful action or state change. Keep secondary controls visually quieter.
- Use mobile `androidx.compose.material3` components. Match the installed API surface. If an Expressive API is missing, compose the design with stable components and theme tokens. State the substitution.
- For settings, adapt [AdaptiveSettings.kt](references/AdaptiveSettings.kt). Pass localized text, stable unique IDs and current values. Derive `sideBySide` from usable pane width and posture in the host. A separating hinge needs a fold-aware layout.

## Implement behavior

- Keep business state in the existing owner. Collect flows with lifecycle awareness. Pass immutable state and event callbacks to screen content. Save only transient UI state locally. Keep navigation data small and restore by ID.
- Cover applicable loading, empty, error, retry, offline and content states. Preserve existing content during refresh when possible. Keep actions reachable with the IME open and restore focus after dismissing overlays.
- Give each action one semantic target. Use strings and plurals from resources, meaningful roles, logical traversal order and at least 48 dp touch targets. Pair color cues with text, shape or icons.
- Use [visual-fx](../visual-fx/SKILL.md) when a requested material, sensor response or custom effect requires a rendering decision. If the effect was already selected, keep that decision. Keep basic layout, interaction and accessibility functional with effects disabled.

## Verify the result

- Compile the affected variant and run relevant UI tests. Exercise actions, system Back, state restoration, resize, keyboard focus and TalkBack where available.
- Inspect the running screen at compact and expanded widths, in landscape and split screen, with large text, long translations, RTL and supported light/dark themes. Exercise relevant states and both scroll boundaries.
- Check contrast, clipping, touch bounds, animation endpoints, IME overlap and system bars. Fix issues in scope and inspect the corrected states. Report tested configurations, captures and gaps. Separate preview evidence from emulator and device evidence.
