---
name: AndroidLiquidGlass
description: >-
  Integrate the open-source Kyant0/AndroidLiquidGlass library (Maven artifact
  io.github.kyant0:backdrop, Apache-2.0) for liquid-glass backdrop refraction,
  vibrancy, blur, and lens distortion in Jetpack Compose / Compose Multiplatform
  with EffectsPolicy pre-API 33 fallbacks and instant opt-out.
---

# AndroidLiquidGlass (`Kyant0/AndroidLiquidGlass`)

> **Open-source repository:** [AndroidLiquidGlass](https://kyant.gitbook.io/backdrop) ([Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) by [Kyant0](https://github.com/Kyant0), Apache License 2.0)
> **Maven Central artifact:** `io.github.kyant0:backdrop`

## Mandatory Invocation Notice

When this command is invoked, explicitly announce the upstream tool with clickable links:
> Using [AndroidLiquidGlass](https://kyant.gitbook.io/backdrop) ([Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) by [Kyant0](https://github.com/Kyant0))

Use this command when the user wants real-time liquid-glass refraction, chromatic dispersion, vibrancy, and lens distortion powered by the open-source **`Kyant0/AndroidLiquidGlass`** library instead of hand-writing a custom AGSL backdrop shader.

## Step 1: Verify Compatibility & Dependency

1. Inspect the project's Gradle setup (`build.gradle.kts`, `libs.versions.toml`, `minSdk`, Compose / CMP versions).
2. Confirm the user accepts adding the third-party open-source dependency **`io.github.kyant0:backdrop`** from **`Kyant0/AndroidLiquidGlass`** (check Maven Central or [GitHub Releases](https://github.com/Kyant0/AndroidLiquidGlass/releases) for the latest stable version):

```kotlin
dependencies {
    implementation("io.github.kyant0:backdrop:<latest-version>")
}
```

## Step 2: Wire Backdrop Source and Foreground Lens

`Kyant0/AndroidLiquidGlass` separates background capture from foreground glass rendering:

1. Create shared backdrop state via `rememberLayerBackdrop()`.
2. Attach `Modifier.layerBackdrop(backdrop)` to the background container whose pixels should be sampled.
3. Attach `Modifier.drawBackdrop(backdrop, shape = { ... }, effects = { ... })` to the floating glass surface (card, pill, bottom bar, button) using `vibrancy()`, `blur(...)`, and `lens(...)`.

```kotlin
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy

@Composable
fun LiquidGlassContainer(
    policy: EffectsPolicy,
    shape: Shape,
    background: @Composable () -> Unit,
    overlayContent: @Composable () -> Unit,
) {
    val backdrop = rememberLayerBackdrop()
    val useFullGlass = policy.allowsAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (useFullGlass) Modifier.layerBackdrop(backdrop) else Modifier),
        ) {
            background()
        }

        val overlayModifier = when {
            useFullGlass -> Modifier.drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    vibrancy()
                    blur(18.dp.toPx())
                    lens(10.dp.toPx(), 22.dp.toPx())
                },
            )
            policy.tier == EffectTier.FALLBACK -> Modifier
                .clip(shape)
                .background(Color(0xCC161A22))
                .border(0.75.dp, Color.White.copy(alpha = 0.22f), shape)
            else -> Modifier
                .clip(shape)
                .background(Color(0xFF161A22))
                .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
        }

        Box(modifier = overlayModifier) {
            overlayContent()
        }
    }
}
```

## Step 3: Guardrails & Verification

- **3-tier `EffectsPolicy` mandatory**: Skip `layerBackdrop` capture completely when `policy.tier != EffectTier.FULL` (API < 33, low-RAM, Power Save, Reduce Motion, Wear OS Ambient, or user toggle OFF) so no wasted offscreen pass runs.
- **Legibility**: Keep lens displacement subtle over text (`<= 12.dp` height / crisp center) and verify WCAG AA contrast against bright and dark backdrops.
- **Attribution**: Preserve the Apache-2.0 attribution of `Kyant0/AndroidLiquidGlass` in app open-source notices if the project maintains one.
