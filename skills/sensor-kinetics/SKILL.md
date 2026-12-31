---
name: sensor-kinetics
description: >-
  Connect Android motion sensors (TYPE_ROTATION_VECTOR, TYPE_GRAVITY, TYPE_ACCELEROMETER)
  and tactile haptics (VibrationEffect.Composition) to Jetpack Compose shaders and
  3D graphicsLayer tilt with neutral-pose calibration, low-pass smoothing, and zero
  per-frame recompositions.
---

# Sensor Kinetics & Synchronized Haptics

Make surfaces respond like physical objects held in the hand — smooth, damped, calibrated to the user's natural grip, and free of jitter or battery drain.

## Step 1: Sensor Selection & Calibration Strategy

Read `references/tilt-sensor-controller.kt` and adapt it to the project:

1. **Sensor fallback chain**:
   - Prefer `Sensor.TYPE_ROTATION_VECTOR` (hardware-fused gyro + accelerometer, minimal drift and jitter).
   - Fallback to `Sensor.TYPE_GRAVITY` (smooth gravity vector without linear acceleration spikes).
   - Final fallback to `Sensor.TYPE_ACCELEROMETER` (heavier low-pass smoothing needed).
   - If **no sensor** is available or `policy.allowsSensors == false`, expose `Offset.Zero` or allow touch-drag overrides cleanly without crashing.
2. **Neutral-pose calibration (critical for luxury feel)**:
   - Never assume the user holds their phone flat on a table (`pitch = 0`).
   - Capture the first smoothed reading after `ON_RESUME` as the **neutral reference pose** (with slow drift recentering over several seconds so changing posture never pins specular light to one edge).
   - Map `±25°` around neutral into normalized `-1f..1f` tilt coordinates (`TiltState.offset`).
3. **Smoothing, Deadzone & Throttling**:
   - Apply exponential moving average (EMA, `alpha ≈ 0.14f` for rotation vector, `0.08f` for raw accelerometer).
   - Suppress micro-jitter below `0.004f` delta.
   - Use `SensorManager.SENSOR_DELAY_GAME` (~50Hz) and throttle UI updates to the display refresh interval (~16ms on 60Hz, ~8ms on 120Hz). Never poll at `SENSOR_DELAY_FASTEST`.

## Step 2: Zero-Recomposition Pipeline

1. **Do NOT store fast sensor values in `remember { mutableStateOf(...) }` read in a Composable body.**
2. Hold tilt in a lightweight `TiltState` whose `mutableStateOf(Offset.Zero)` (or `MutableState`) is read **only** inside:
   - `Modifier.graphicsLayer { rotationX = ...; rotationY = ...; cameraDistance = 12f * density }`
   - `onDrawWithContent { val tilt = tiltState.offset; shader.setFloatUniform(...) }`
3. Bind registration strictly to `Lifecycle.Event.ON_RESUME` and `unregisterListener` in `ON_PAUSE` + `onDispose`. When `policy.allowsSensors` flips to `false`, unregister immediately and reset tilt smoothly to `Offset.Zero`.
4. **Display Always-On (AOD) / Ambient Prohibition (`[BLOCKER]`):** Never register or keep any motion sensors active while the app is running in **Display Always-On** (AOD / Doze / Ambient Mode: `policy.isAmbient == true`, `Display.STATE_DOZE`, `Display.STATE_DOZE_SUSPEND`, `Display.STATE_OFF`, or `PowerManager.isInteractive == false`). Monitor display state changes and immediately call `unregisterListener` + `state.reset()` on entering AOD.

## Step 3: Subtle Physical 3D Tilt Ranges

Keep 3D perspective subtle — exaggerated rotation feels like a 2012 gimmick:
- Hero cards / collectibles: max `rotationX` / `rotationY` of **`4f..7f` degrees**, `cameraDistance = 12f * density`.
- Specular / foil shader light sweep: full `-1f..1f` normalized tilt gives rich visual response even with minimal geometry tilt.
- Interactive buttons / dials: `0f..2.5f` degrees max, rely primarily on specular shift and haptic detent.

## Step 4: Synchronized Hardware Haptics (Android 11+ / API 30+)

Pair physical motion thresholds (card reveal, magnetic snap, bezel notch, detent crossing) with hardware haptic primitives:
- Check `policy.allowsHaptics` before vibrating.
- On API 30+, query `vibrator.areAllPrimitivesSupported(PRIMITIVE_LOW_TICK)` (or `PRIMITIVE_TICK` / `PRIMITIVE_THUD`) once and cache the result.
- Prefer short, crisp compositions (`PRIMITIVE_LOW_TICK` at `0.35f` scale for detents; `PRIMITIVE_QUICK_RISE` + `PRIMITIVE_THUD` for card lock-in).
- Fallback cleanly to `HapticFeedbackType.TextHandleMove` / `LongPress` on older devices without throwing.
