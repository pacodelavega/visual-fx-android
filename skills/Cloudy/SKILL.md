---
name: Cloudy
description: >-
  Integrate the open-source skydoves/Cloudy library (Maven artifact
  com.github.skydoves:cloudy, Apache-2.0) for GPU-accelerated blur with
  older-Android fallbacks, Liquid Glass, and Mirage shaders in Jetpack Compose /
  Compose Multiplatform with EffectsPolicy guardrails and instant opt-out.
---

# Cloudy (`skydoves/Cloudy`)

> **Open-source repository:** [Cloudy](https://skydoves.github.io/Cloudy/) ([skydoves/Cloudy](https://github.com/skydoves/Cloudy) by [skydoves](https://github.com/skydoves), Apache License 2.0)
> **Maven Central artifact:** `com.github.skydoves:cloudy`

## Mandatory Invocation Notice

When this command is invoked, explicitly announce the upstream tool with clickable links:
> Using [Cloudy](https://skydoves.github.io/Cloudy/) ([skydoves/Cloudy](https://github.com/skydoves/Cloudy) by [skydoves](https://github.com/skydoves))

## Step 1: Verify Compatibility & Dependency

1. Inspect the project's Gradle setup (`build.gradle.kts`, `libs.versions.toml`, `minSdk`, Compose / CMP targets).
2. Check [skydoves.github.io/Cloudy](https://skydoves.github.io/Cloudy/) and [GitHub Releases](https://github.com/skydoves/Cloudy/releases) for the latest release matching the project's Compose / KMP version (note that blur-only 0.x releases vs newer KMP releases adding `Modifier.liquidGlass` and `Modifier.mirage` have different APIs).
3. Confirm the user approves adding `com.github.skydoves:cloudy` from Maven Central:

```kotlin
dependencies {
    implementation("com.github.skydoves:cloudy:<latest-version>")
}
```

## Step 2: Select Cloudy Effect & Wire `EffectsPolicy`

`skydoves/Cloudy` offers three effect families (availability depends on the pinned release — check the installed artifact docs first):
- **`Modifier.cloudy(...)`**: self-blur and backdrop blur with fallback support for older Android versions.
- **`Modifier.liquidGlass(...)`**: SDF-edge refractive glass lenses with chromatic dispersion.
- **`Modifier.mirage(...)`**: cross-platform shader pipeline (AGSL on Android, SkSL on Skiko targets) for iridescence, specular, and custom shaders.

Always gate Cloudy modifiers behind the 3-tier `EffectsPolicy`:

```kotlin
val effectModifier = when {
    policy.allowsAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> Modifier
        .clip(shape)
        // Apply Modifier.cloudy(...), Modifier.liquidGlass(...), or Modifier.mirage(...)
        // matching the pinned skydoves/Cloudy release API
    policy.tier == EffectTier.FALLBACK -> Modifier
        .clip(shape)
        // Optional lightweight fallback: translucent tint + hairline highlight
        // (or Cloudy's own older-API blur only when !isLowRamDevice && !isPowerSaveMode)
        .background(Color(0xD9181C24))
        .border(0.75.dp, Color.White.copy(alpha = 0.20f), shape)
    else -> Modifier
        .clip(shape)
        .background(Color(0xFF181C24))
        .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
}
```

## Step 3: Guardrails & Verification

- **Zero CPU blur overhead when `OFF` or low-power**: Even though Cloudy supports older-Android CPU fallback blur, bypass Cloudy completely when `policy.tier == EffectTier.OFF` (user opt-out, Reduce Motion, Wear OS Ambient Mode) and avoid CPU blur on `isLowRamDevice` / `isPowerSaveMode` devices.
- **Avoid list-wide blurs**: Restrict blur, liquid glass, and mirage passes to focal hero containers, bars, or sheets — never every item inside a scrolling `LazyColumn`.
- **Attribution**: Preserve Apache-2.0 notices for `skydoves/Cloudy` if the app tracks OSS licenses.
