---
name: agsl-fx-architecture
description: >-
  Architect safe, toggleable visual effects for Android and Wear OS Jetpack Compose apps.
  Use when introducing shaders, tilt lighting, optical glass, or physical micro-interactions
  so every effect supports pre-API 33 fallback, low-RAM/power-save degradation, reduced motion,
  and a user opt-out toggle.
---

# AGSL FX Architecture

Design tactile Android and Wear OS visuals as crafted physical materials, never as fragile web-style overlays. Every visual effect MUST sit behind a unified `EffectsPolicy` so it works on all API levels and turns off cleanly.

## Step 1: Respect Project Scope & Platform Rules

1. Inspect the repository's existing settings/preferences and rules before adding new state.
   - If the app already has a visual-effects toggle (for example, `visualEffectsEnabled` in DataStore), wire `EffectsPolicy` to it instead of inventing a duplicate setting.
   - Respect project-level platform rules (for example, never create Wear OS modules in a single-APK phone-only repository).
   - Keep the project's toolchain frozen: never silently bump `minSdk`, `targetSdk`, `compileSdk`, Kotlin, AGP, or Gradle versions, and never introduce `alpha`/`beta`/`rc` effect-library versions without explicit user approval.
2. Decide between custom AGSL vs. an existing open-source repository (strictly 1 external repository = 1 isolated skill; never mix multiple third-party dependencies in one skill):
   - Use **custom AGSL** (`agsl-materials`) for bespoke zero-dependency surfaces (brushed metal, foil sheen, ceramic/enamel depth, Fresnel rim, subtle paper grain, sensor-lit specular bands, watch dial highlights).
   - Route to the dedicated isolated skill when the user wants a specific third-party upstream project (all Gradle coordinates and APIs live strictly inside each skill, gated behind `EffectsPolicy`):
     - `/Haze` — [chrisbanes/haze](https://github.com/chrisbanes/haze) (backdrop blur & glassmorphism).
     - `/Cloudy` — [skydoves/Cloudy](https://github.com/skydoves/Cloudy) (GPU/fallback blur, Liquid Glass, Mirage shaders).
     - `/AndroidLiquidGlass` — [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) (liquid-glass refraction, vibrancy, blur, lens distortion).
     - `/Liquid` — [FletchMcKee/liquid](https://github.com/FletchMcKee/liquid) (`RuntimeShader` liquid glass & frosted lenses for Compose / CMP).
     - `/Prismal` — [styropyr0/Prismal](https://github.com/styropyr0/Prismal) (OpenGL ES 2.0 glass refraction & blur for Android Views).
     - `/PrismalAGSL` — [styropyr0/PrismalAGSL](https://github.com/styropyr0/PrismalAGSL) (Jetpack Compose + AGSL Snell's-law refraction & specular/Fresnel highlights).
     - `/ShaderX` — [Debanshu777/ShaderX](https://github.com/Debanshu777/ShaderX) (Compose Multiplatform AGSL + SkSL wrapper).
     - `/ShaderBox` — [rmnkhr/shaderbox](https://github.com/rmnkhr/shaderbox) (AGSL + Compose reference showcase).
     - `/agsl-fun` — [jurajkusnier/agsl-fun](https://github.com/jurajkusnier/agsl-fun) (AGSL `RuntimeShader` experiments & Shadertoy-to-AGSL reference).

## Step 2: Implement the 3-Tier `EffectTier` Contract

Read `references/effects-policy.kt` and adapt it into the project's theme/UI foundation layer:

| Tier | Trigger Conditions | Rendering Contract |
| :--- | :--- | :--- |
| **`FULL`** | `SDK_INT >= 33`, user toggle ON, `!isLowRamDevice`, `!isPowerSaveMode`, `ANIMATOR_DURATION_SCALE > 0f`, not Wear OS Ambient | Full AGSL `RuntimeShader` / `RenderEffect` + optional sensor/rotary coupling + hardware haptic primitives. |
| **`FALLBACK`** | `SDK_INT < 33`, OR `isLowRamDevice`, OR `isPowerSaveMode`, OR Wear OS battery saver (with user toggle ON and animations enabled) | Pure Compose `Brush.linearGradient` / `radialGradient`, `BlendMode.Screen` / `Overlay`, `drawWithCache` hairline bevels, lightweight springs. Zero `RuntimeShader`. |
| **`OFF`** | User toggle OFF, OR `ANIMATOR_DURATION_SCALE == 0f` (Reduce Motion), OR Display Always-On / Wear OS `isAmbient == true` | Zero shaders, zero sensor listeners, zero continuous animations. Static crafted surface (crisp stroke, subtle static depth, clean contrast). |

Expose the resolved policy through `LocalEffectsPolicy` (`staticCompositionLocalOf` or `compositionLocalOf`) at the app's root theme composable.

## Step 3: Enforce Anti-Web Physical Craft

Reject generic cross-platform/web tropes:
- **No neon soup or muddy drop shadows**: use directional light (single consistent top-left or sensor-driven light vector), hairline metallic/specular borders (`0.5.dp`–`1.dp`), and narrow anisotropic highlights.
- **Keep geometry intact & respect safe areas**: always preserve container shapes (`clip(shape)`), respect system bars / `WindowInsets` / keyboard insets so nothing is clipped under OS chrome, keep touch targets >= `48.dp`, prevent layout shifts when toggling `EffectTier` or interactive states, and keep text legibility >= WCAG AA regardless of highlight angle.
- **Visual restraint & one focal material per surface**: do not stack 3 competing animated shaders on the same screen, never let decorative glows compete with content or overlap it with floating badges, and never add meaningless decorative controls or `"Coming soon"` placeholders. Reserve hero effects for primary cards, dials, or focal actions; keep utilitarian screens (lists, settings, forms) calm and solid.

## Step 4: Verification Checklist

Before completing any feature using this architecture:
1. Verify `EffectTier.OFF` leaves zero active sensor listeners and renders a cohesive static design.
2. Force `EffectTier.FALLBACK` in a Compose `@Preview` or debug toggle to confirm API < 33 devices look intentional with no black boxes or clipped strokes.
3. Verify `EffectTier.FULL` on a physical API 33+ device (or Wear OS device) and inspect frame stability (`adb shell dumpsys gfxinfo <pkg> framestats`).
