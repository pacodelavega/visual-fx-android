# Wear OS Rotary Bezel Sheen & Ambient Cutoff Patterns

## 1. Circular Bezel Specular Arc (AGSL — Wear OS 4+ / API 33+)

Rotates a narrow sapphire-crystal / machined-bezel specular glint smoothly around the circular edge as the user turns the crown (RSB) or tilts their wrist, dissolving into `#000000` at the rim.

[Open the shader source](../assets/bezel.agsl)

### Wear OS 3 (API 30–32) Fallback (`EffectTier.FALLBACK`)

Draw a `2.dp` stroked circular arc (`drawArc`) centered at `uAngleRad` (converted to degrees) using a 3-stop `Brush.sweepGradient` (`Transparent -> accent.copy(alpha = 0.45f) -> Transparent`), rotated inside `withTransform({ rotate(degrees) })`.

### Ambient Mode (`isAmbient == true` -> `EffectTier.OFF`)

Return `Modifier` unchanged (do not allocate `RuntimeShader`, do not draw sweep gradients, keep background `#000000`).

---

## 2. Rotary Crown Wiring (Zero-Recomposition + Haptic Detents)

```kotlin
// Inside a Wear OS screen composable:
val focusRequester = remember { FocusRequester() }
var rotaryAngleRad by remember { mutableFloatStateOf(-2.35f) } // 10:10 studio angle default
var pendingAngle by remember { mutableFloatStateOf(0f) }
val detentStepRad = (15.0 * Math.PI / 180.0).toFloat()

// Request focus only while this dial owns rotary input.
LaunchedEffect(isDialActive, policy.isAmbient) {
    if (isDialActive && !policy.isAmbient) focusRequester.requestFocus()
}

// Apply to a dedicated interactive dial. Keep app navigation independent of effects.
Modifier
    .focusRequester(focusRequester)
    .onRotaryScrollEvent { event ->
        if (!isDialActive || policy.isAmbient || policy.tier == EffectTier.OFF) {
            return@onRotaryScrollEvent false
        }
        val delta = event.verticalScrollPixels * 0.008f
        rotaryAngleRad += delta
        pendingAngle += delta
        if (kotlin.math.abs(pendingAngle) >= detentStepRad) {
            pendingAngle %= detentStepRad
            haptics.detentTick(enabled = policy.allowsHaptics, strength = 0.32f)
        }
        true
    }
    .focusable()
```

Read the angle during drawing or in a graphics layer. If the crown already controls a value or a list, update the effect from the existing handler to preserve its semantics. Use the screen’s active state for `isDialActive`, the [effects policy](../../agsl-fx-architecture/references/effects-policy.kt) for `policy`, and [TactileHaptics](../../sensor-kinetics/references/tilt-sensor-controller.kt) for `haptics`.
