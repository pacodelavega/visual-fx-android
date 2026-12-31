---
name: PrismalAGSL
description: >-
  Integrate the open-source styropyr0/PrismalAGSL library (Jetpack Compose + AGSL
  RuntimeShader/RenderEffect, MIT, JitPack) for Snell's-law glass refraction,
  dual-pass Gaussian blur, specular and Fresnel rim highlights, and spring-driven
  controls with EffectsPolicy fallbacks and opt-out.
---

# PrismalAGSL (`styropyr0/PrismalAGSL`)

> **Open-source repository:** [PrismalAGSL](https://styropyr0.github.io/PrismalAGSL/) ([styropyr0/PrismalAGSL](https://github.com/styropyr0/PrismalAGSL) by [styropyr0](https://github.com/styropyr0), MIT License)
> **Distribution (JitPack):** `com.github.styropyr0:PrismalAGSL:<tag>`

## Mandatory Invocation Notice

When this command is invoked, explicitly announce the upstream tool with clickable links:
> Using [PrismalAGSL](https://styropyr0.github.io/PrismalAGSL/) ([styropyr0/PrismalAGSL](https://github.com/styropyr0/PrismalAGSL) by [styropyr0](https://github.com/styropyr0))

## Scope Check

- `styropyr0/PrismalAGSL` targets **Jetpack Compose + AGSL (`RuntimeShader` / `RenderEffect`, API 33+)** with built-in graceful fallbacks.
- If the target screen uses legacy **Android Views (XML / OpenGL ES 2.0)**, switch to the separate `/Prismal` skill (`styropyr0/Prismal`) instead.

## Step 1: Configure JitPack & Dependency

1. Confirm the user approves adding JitPack (`https://jitpack.io`) and the open-source MIT dependency **`com.github.styropyr0:PrismalAGSL`** from [styropyr0/PrismalAGSL](https://github.com/styropyr0/PrismalAGSL).
2. Check [GitHub Releases](https://github.com/styropyr0/PrismalAGSL/releases) for the latest release tag before pinning `<latest-tag>`:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven(url = "https://jitpack.io")
    }
}

// module build.gradle.kts
dependencies {
    implementation("com.github.styropyr0:PrismalAGSL:<latest-tag>")
}
```

## Step 2: Integrate Behind `EffectsPolicy`

1. Inspect the installed release's public Compose modifiers/components from `styropyr0/PrismalAGSL` before writing call sites so names match the exact pinned tag.
2. Wrap every PrismalAGSL surface behind the app's 3-tier `EffectsPolicy`:
   - **`EffectTier.FULL`** (`SDK_INT >= 33` and `policy.allowsAgsl`): Enable PrismalAGSL backdrop sampling, dual-pass Gaussian blur, Snell's-law refraction, and specular/Fresnel rim highlights.
   - **`EffectTier.FALLBACK`** (API < 33 / low-RAM / Power Save): Render a translucent tinted Compose surface + `0.75.dp` top-left highlight border (skip multi-pass GPU capture).
   - **`EffectTier.OFF`** (user opt-out / Reduce Motion / Wear OS Ambient Mode): Render a static surface with zero shader passes and zero spring animation loops.
3. Verify frame stability on a real device with `adb shell dumpsys gfxinfo <pkg> framestats`.
4. Preserve the MIT License attribution for `styropyr0/PrismalAGSL`.
