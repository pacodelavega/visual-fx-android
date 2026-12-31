# Wear OS Horology FX

Design Wear OS surfaces like physical watch instruments (mechanical dials, ceramic bezels, sapphire crystals), never shrunken phone cards or web dashboards. For screen layout, follow the [Wear OS workflow](../SKILL.md) and [component guide](component-mapping.md).

> **Scope Guard:** Only apply this skill inside an actual Wear OS module (`androidx.wear.compose`). Never introduce Wear OS modules or companion apps into repositories that explicitly prohibit them.

## Step 1: Horology Visual Discipline

1. **True-Black Bezel Fusion (`#000000`)**:
   - Fade outer circular edges cleanly into `#000000` so the OLED display dissolves seamlessly into the physical watch case.
   - Reject generic web defaults across all Wear OS views: no hard rectangular boxes, nested cards, dropdown menus, floating chips, dashboard grids, or full-bleed bright backgrounds. Adhere strictly to physical watch complications and mechanical dial instrumentation.
2. **Radial Geometry & Minimalism on All Dials**:
   - Anchor highlights, arcs, tick marks, and progress sweeps to the round dial center (`length(uv - 0.5)` and `atan(p.y, p.x)`).
   - Keep every dial minimal enough to fit, stay legible, and look balanced even on compact watches (such as `40 mm` round dials): eliminate redundant explanatory text, secondary timers, countdown restatements, and system status restatements. Display only primary domain content and essential interactive directions.
3. **Typography Hierarchy Invariant**:
   - Follow the project's Wear Material typography scale (`MaterialTheme.typography`) consistently across all Wear OS views; never mix arbitrary font families or ad-hoc weights on a dial.

## Step 2: Rotary & Wrist-Tilt Interaction (Event-Driven, Never 60fps Idle)

Read `wear-rotary-ambient.md` for complete patterns:

1. **Primary Input — Rotating Side Button / Bezel (RSB)**:
   - Wire `Modifier.onRotaryScrollEvent` (with `FocusRequester` + `focusable()`) to rotate an optical specular highlight or machined dial sheen around the rim.
   - Trigger `TactileHaptics.detentTick()` on each angular notch (for example, every `15°` or discrete item step).
2. **Secondary Input — Wrist Tilt (Burst-Only)**:
   - On Wear OS, continuous `SENSOR_DELAY_GAME` drains battery quickly.
   - Use `SENSOR_DELAY_UI` (~15–20 Hz) only while the watch face / active screen is interactive, with a short inactivity timeout (for example, 4–6 seconds after wrist wake or touch) that rests specular light at a clean `10:10` studio angle.

## Step 3: Mandatory Ambient / Always-On Display (AOD) Cutoff

1. Detect Ambient / Always-On Display with `AmbientLifecycleObserver` or the app’s existing ambient state and pass `isAmbient = true` into `rememberEffectsPolicy(...)`.
2. When `isAmbient == true` (Display Always-On / Doze / Ambient):
   - `EffectTier` MUST collapse to **`OFF`**.
   - Keep zero active motion sensors (`TYPE_ROTATION_VECTOR`, `TYPE_GRAVITY`, `TYPE_ACCELEROMETER`, etc.) — unregister all sensor listeners immediately.
   - Disable all AGSL shaders, gradients, and continuous animations.
   - Render minimalist high-contrast outlines/numerals on `#000000` with low On-Pixel Ratio (OPR < 15%) to protect OLED panels from burn-in.

## Step 4: Wear OS API Level & Fallback Reality

- Wear OS 4 is Android 13 (API 33 — supports AGSL `RuntimeShader`).
- Wear OS 3 is Android 11 (API 30 — **NO AGSL**).
- Always pair every dial shader with a pure-Compose `Canvas` / `Brush.sweepGradient` Tier 1 fallback so Wear OS 3 watches render a similar radial effect.
