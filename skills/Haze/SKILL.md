---
name: Haze
description: >-
  Integrate the open-source chrisbanes/haze library (Maven artifacts
  dev.chrisbanes.haze:haze, haze-blur, haze-glass, Apache-2.0) for hardware-accelerated
  backdrop blur and glassmorphism in Jetpack Compose / Compose Multiplatform with
  EffectsPolicy fallbacks and instant opt-out.
---

# Haze (`chrisbanes/haze`)

> **Open-source repository:** [Haze](https://chrisbanes.github.io/haze/) ([chrisbanes/haze](https://github.com/chrisbanes/haze) by [chrisbanes](https://github.com/chrisbanes), Apache License 2.0)
> **Maven Central artifacts:** `dev.chrisbanes.haze:haze` (+ `haze-blur`, `haze-blur-materials`, `haze-glass`)

## Mandatory Invocation Notice

When this command is invoked, explicitly announce the upstream tool with clickable links:
> Using [Haze](https://chrisbanes.github.io/haze/) ([chrisbanes/haze](https://github.com/chrisbanes/haze) by [chrisbanes](https://github.com/chrisbanes))

## Step 1: Verify Compatibility & Modular Dependencies

1. Inspect the project's Gradle setup (`build.gradle.kts`, `libs.versions.toml`, `minSdk`, Compose / CMP version).
2. Check [chrisbanes.github.io/haze](https://chrisbanes.github.io/haze/) and [GitHub Releases](https://github.com/chrisbanes/haze/releases) for the latest matching version (Haze 1.x vs Haze 2.x module split and API syntax differ; align all `dev.chrisbanes.haze:*` artifacts to the exact same version).
3. Confirm the user approves adding Maven Central dependencies from `chrisbanes/haze`:

```kotlin
dependencies {
    implementation("dev.chrisbanes.haze:haze:<latest-version>")
    implementation("dev.chrisbanes.haze:haze-blur:<latest-version>")
    // Optional: prebuilt materials or glass refraction module
    // implementation("dev.chrisbanes.haze:haze-blur-materials:<latest-version>")
    // implementation("dev.chrisbanes.haze:haze-glass:<latest-version>")
}
```

## Step 2: Wire `HazeState` Behind `EffectsPolicy`

Link the scrollable/background content (`Modifier.hazeSource(state)`) to the floating bar/card overlay (`Modifier.hazeEffect(state)`), gated by the 3-tier `EffectsPolicy`:

```kotlin
val hazeState = rememberHazeState()
val useHaze = policy.allowsAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .then(if (useHaze) Modifier.hazeSource(state = hazeState) else Modifier),
    ) {
        // Underlying content
    }

    val overlayModifier = when {
        useHaze -> Modifier
            .clip(shape)
            .hazeEffect(state = hazeState) {
                // Configure blur/tint/glass according to the pinned Haze version
            }
        policy.tier == EffectTier.FALLBACK -> Modifier
            .clip(shape)
            .background(Color(0xD9161A22))
            .border(0.75.dp, Color.White.copy(alpha = 0.20f), shape)
        else -> Modifier
            .clip(shape)
            .background(Color(0xFF161A22))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
    }

    Box(modifier = overlayModifier) {
        // Foreground controls
    }
}
```

## Step 3: Guardrails & Verification

- **Disable `hazeSource` when `OFF` or `FALLBACK`**: Do not pay for offscreen backdrop capture when effects are disabled (user toggle OFF, Reduce Motion, Power Save, low-RAM, or Wear OS Ambient Mode).
- **Verify exact API against the pinned release**: Always match `hazeEffect` / `HazeStyle` / `blurEffect` syntax to the exact installed Haze major version.
- **Legibility**: Ensure foreground labels over blurred scrolling feeds keep >= WCAG AA contrast across light and dark scrolled items.
- **Attribution**: Preserve Apache-2.0 notices for `chrisbanes/haze` if the app tracks OSS licenses.
