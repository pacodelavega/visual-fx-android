# AGSL Material Recipes & Fallbacks

Use these AGSL sources on API 33+ with the accompanying Compose fallbacks. Load the shader text once, outside the draw loop. For the Kotlin example, bind the text of `foil.agsl` to `ANISOTROPIC_FOIL_AGSL`.

---

## 1. Anisotropic Specular Foil / Lacquered Card Sheen (Overlay)

Best for hero cards, badges, and collectible surfaces tilted by `TiltState` (`tiltX`, `tiltY` in `-1f..1f`).

[Open the shader source](../assets/foil.agsl)

### Compose Wiring (Zero-Recomposition + API < 33 Fallback)

```kotlin
fun Modifier.anisotropicFoilOverlay(
    policy: EffectsPolicy,
    shape: Shape,
    tint: Color = Color(0xFFF6D78E),
    intensity: Float = 0.26f,
    grain: Float = 0.02f,
    tiltProvider: () -> Offset, // x,y in -1f..1f; read only during draw
): Modifier {
    if (policy.tier == EffectTier.OFF || policy.isAmbient) {
        return this.clip(shape)
    }
    if (policy.allowsAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        return this
            .clip(shape)
            .drawWithCache {
                val shader = RuntimeShader(ANISOTROPIC_FOIL_AGSL)
                val brush = ShaderBrush(shader)
                onDrawWithContent {
                    drawContent()
                    val tilt = tiltProvider()
                    shader.setFloatUniform("uResolution", size.width, size.height)
                    shader.setFloatUniform("uTilt", tilt.x, tilt.y)
                    shader.setFloatUniform("uTint", tint.red, tint.green, tint.blue)
                    shader.setFloatUniform("uIntensity", intensity)
                    shader.setFloatUniform("uGrain", grain)
                    drawRect(brush = brush, blendMode = BlendMode.Screen)
                }
            }
    }
    // Tier 1 FALLBACK (API < 33 / low-RAM / power save)
    return this
        .clip(shape)
        .drawWithCache {
            val fallbackBrush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.38f to tint.copy(alpha = intensity * 0.22f),
                    0.50f to tint.copy(alpha = intensity * 0.55f),
                    0.62f to tint.copy(alpha = intensity * 0.20f),
                    1.0f to Color.Transparent,
                ),
            )
            onDrawWithContent {
                drawContent()
                drawRect(brush = fallbackBrush, blendMode = BlendMode.Screen)
            }
        }
}
```

---

## 2. Brushed Titanium / Machined Metal Surface (Background Fill)

Best for watch bezels, instrument panels, dark luxury cards, and tactile controls.

[Open the shader source](../assets/brushed-titanium.agsl)

**Fallback (Tier 1):** `Brush.linearGradient` from `baseColor.lighten(0.08f)` at top-left through `baseColor` to `baseColor.darken(0.06f)` at bottom-right + `0.75.dp` hairline border fading from white `0.18f` top-left to transparent bottom-right.

---

## 3. Optical Edge-Refracted Glass (`RenderEffect` Filter)

Applies subtle edge lensing and rim highlight to underlying composable content via `RenderEffect.createRuntimeShaderEffect(shader, "content")`. Keeps the center crisp for typography readability while curving light near the rim.

[Open the shader source](../assets/optical-glass.agsl)

**Fallback (Tier 1):** Semi-translucent tinted surface (`0.82f` alpha) + inner top-left `1.dp` highlight stroke (`Color.White.copy(alpha = 0.22f)`).
**Static (Tier 0 / OFF):** Solid or crisp opaque surface with `1.dp` neutral border.

---

## 4. Matte Ceramic / Enamel Radial Depth (Background Fill)

Soft, non-glossy depth suited for calm hero screens without harsh specular lines.

[Open the shader source](../assets/ceramic.agsl)

**Fallback (Tier 1)** `Brush.radialGradient(colors = listOf(coreColor, edgeColor))`. For OFF use a solid fill.
