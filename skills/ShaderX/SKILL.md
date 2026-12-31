---
name: ShaderX
description: >-
  Integrate the open-source Debanshu777/ShaderX library (Maven artifact
  io.github.debanshu777:shaderx, Apache-2.0) for cross-platform Compose
  Multiplatform shaders (AGSL on Android API 33+ and SkSL on iOS, Desktop,
  WasmJS) with EffectsPolicy fallbacks and opt-out.
---

# ShaderX (`Debanshu777/ShaderX`)

> **Open-source repository:** [ShaderX](https://debanshu777.github.io/ShaderX/) ([Debanshu777/ShaderX](https://github.com/Debanshu777/ShaderX) by [Debanshu777](https://github.com/Debanshu777), Apache License 2.0)
> **Maven Central artifact:** `io.github.debanshu777:shaderx`

## Mandatory Invocation Notice

When this command is invoked, explicitly announce the upstream tool with clickable links:
> Using [ShaderX](https://debanshu777.github.io/ShaderX/) ([Debanshu777/ShaderX](https://github.com/Debanshu777/ShaderX) by [Debanshu777](https://github.com/Debanshu777))

Use this command when the user wants a cross-platform Compose Multiplatform (KMP/CMP) shader pipeline powered by the open-source **`Debanshu777/ShaderX`** library — running **AGSL** on Android (API 33+) and **SkSL** (via Skiko) on iOS, Desktop (JVM), and WasmJS behind a single `Modifier.shaderEffect(...)` API.

## Step 1: Verify Project Targets & Dependency

1. Inspect `build.gradle.kts` and `libs.versions.toml` to confirm this is a Kotlin/Compose Multiplatform project (or Android API 33+ project that wants ShaderX's composable effect chaining).
2. Note upstream requirements: check [Debanshu777/ShaderX](https://github.com/Debanshu777/ShaderX) and Maven Central for the latest version, Kotlin/Compose Multiplatform compatibility, JDK requirement, and Android `minSdk` / API 33 behavior.
3. Confirm the user approves adding the open-source dependency **`io.github.debanshu777:shaderx`**:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.debanshu777:shaderx:<latest-version>")
        }
    }
}
```

## Step 2: Wire `Modifier.shaderEffect` Behind `EffectsPolicy`

`Debanshu777/ShaderX` supports built-in effects (blur, chromatic aberration, vignette, wave, pixelate, grayscale, etc.), operator chaining (`EffectA() + EffectB()`), animated shaders (`rememberShaderEffect()`), and custom AGSL/SkSL shaders.

Always gate `Modifier.shaderEffect(...)` with the app's `EffectsPolicy` so the user can turn effects off immediately and older/constrained devices degrade safely:

```kotlin
import io.github.debanshu777.shaderx.shaderEffect
// Import specific effects from io.github.debanshu777.shaderx.effects.*

@Composable
fun MultiplatformShaderSurface(
    policy: EffectsPolicy,
    shape: Shape,
    content: @Composable () -> Unit,
) {
    val shaderModifier = when {
        policy.allowsAgsl -> Modifier
            .clip(shape)
            .shaderEffect(/* e.g., VignetteEffect() + ChromaticAberrationEffect() */)
        policy.tier == EffectTier.FALLBACK -> Modifier
            .clip(shape)
            // Pure Compose fallback (gradient/tint/border) for API < 33 or low-RAM/power-save
            .border(0.75.dp, Color.White.copy(alpha = 0.18f), shape)
        else -> Modifier.clip(shape)
    }

    Box(modifier = shaderModifier) {
        content()
    }
}
```

## Step 3: Guardrails & Verification

- **Android API < 33 guard**: If the Android target supports `minSdk < 33`, verify ShaderX's runtime guard or gate `policy.allowsAgsl` with `Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU` on Android actuals so older Android devices fall back cleanly without crashing.
- **Avoid heavy chains**: Keep chained shader passes minimal (1–2 lightweight effects per hero surface) to protect mobile GPU frame budgets.
- **Instant opt-out**: When `policy.tier == EffectTier.OFF` (user toggle OFF or Reduce Motion), do not attach `Modifier.shaderEffect(...)` and stop any animated time loops.
- **Attribution**: Keep Apache-2.0 notices for `Debanshu777/ShaderX` in project license attributions.
