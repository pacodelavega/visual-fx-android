---
name: Liquid
description: >-
  Integrate the open-source FletchMcKee/liquid library (Maven artifact
  io.github.fletchmckee.liquid:liquid, Apache-2.0) for RuntimeShader liquid glass,
  frosted lenses, and backdrop distortion in Jetpack Compose / Compose Multiplatform
  with EffectsPolicy fallbacks and opt-out.
---

# Liquid (`FletchMcKee/liquid`)

> **Open-source repository:** [Liquid](https://fletchmckee.github.io/liquid/) ([FletchMcKee/liquid](https://github.com/FletchMcKee/liquid) by [FletchMcKee](https://github.com/FletchMcKee), Apache License 2.0)
> **Maven Central artifact:** `io.github.fletchmckee.liquid:liquid`

## Mandatory Invocation Notice

When this command is invoked, explicitly announce the upstream tool with clickable links:
> Using [Liquid](https://fletchmckee.github.io/liquid/) ([FletchMcKee/liquid](https://github.com/FletchMcKee/liquid) by [FletchMcKee](https://github.com/FletchMcKee))

Use this command when the user wants `RuntimeShader`-backed liquid glass, frosted lenses, and backdrop distortion using the open-source **`FletchMcKee/liquid`** library (supports Android, Desktop, iOS, macOS, and Web via Compose Multiplatform).

## Step 1: Verify Compatibility & Dependency

1. Inspect the project's Gradle setup (`build.gradle.kts`, `libs.versions.toml`, `minSdk`, Compose / CMP targets).
2. Confirm the user wants to add the open-source dependency **`io.github.fletchmckee.liquid:liquid`** from **`FletchMcKee/liquid`** (check Maven Central or [GitHub Releases](https://github.com/FletchMcKee/liquid/releases) for the latest stable version):

```kotlin
dependencies {
    implementation("io.github.fletchmckee.liquid:liquid:<latest-version>")
}
```

## Step 2: Wire `LiquidState` with `EffectsPolicy`

`FletchMcKee/liquid` uses a shared-state pattern (`rememberLiquidState()`, `Modifier.liquefiable(...)` on background content, `Modifier.liquid(...)` on foreground elements):

```kotlin
import io.github.fletchmckee.liquid.LiquidState
import io.github.fletchmckee.liquid.liquefiable
import io.github.fletchmckee.liquid.liquid
import io.github.fletchmckee.liquid.rememberLiquidState

@Composable
fun LiquidGlassOverlay(
    policy: EffectsPolicy,
    shape: Shape,
    liquidState: LiquidState = rememberLiquidState(),
    background: @Composable () -> Unit,
    overlay: @Composable () -> Unit,
) {
    val useLiquid = policy.allowsAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (useLiquid) Modifier.liquefiable(liquidState) else Modifier),
        ) {
            background()
        }

        val surfaceModifier = when {
            useLiquid -> Modifier
                .clip(shape)
                .liquid(liquidState)
            policy.tier == EffectTier.FALLBACK -> Modifier
                .clip(shape)
                .background(Color(0xCC181C24))
                .border(0.75.dp, Color.White.copy(alpha = 0.20f), shape)
            else -> Modifier
                .clip(shape)
                .background(Color(0xFF181C24))
                .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
        }

        Box(modifier = surfaceModifier) {
            overlay()
        }
    }
}
```

## Step 3: Guardrails & Verification

- **Disable sampling when `OFF` or `FALLBACK`**: Do not attach `Modifier.liquefiable(liquidState)` when `policy.tier != EffectTier.FULL` (API < 33, low-RAM, Power Save, Reduce Motion, Wear OS Ambient, or user toggle OFF).
- **Avoid over-stacking**: Apply `Modifier.liquid` only to focal floating controls (bars, pills, cards), never to every row in a `LazyColumn`.
- **Attribution**: Keep Apache-2.0 notices for `FletchMcKee/liquid` if the project tracks OSS licenses.
