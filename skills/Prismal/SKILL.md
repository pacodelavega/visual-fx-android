---
name: Prismal
description: >-
  Integrate the open-source styropyr0/Prismal library (OpenGL ES 2.0 for Android
  Views, MIT, JitPack) for real-time glassmorphism, optical refraction, blur,
  and chromatic aberration in XML/View-based Android UIs with graceful fallback
  and opt-out.
---

# Prismal (`styropyr0/Prismal`)

> **Open-source repository:** [styropyr0/Prismal](https://github.com/styropyr0/Prismal) by [styropyr0](https://github.com/styropyr0) (MIT License)
> **Distribution (JitPack):** `com.github.styropyr0:Prismal:<tag>`

## Mandatory Invocation Notice

When this command is invoked, explicitly announce the upstream tool with clickable links:
> Using [styropyr0/Prismal](https://github.com/styropyr0/Prismal) by [styropyr0](https://github.com/styropyr0)

## Scope Check

- `styropyr0/Prismal` targets the **Android View system (OpenGL ES 2.0)**.
- If the target screen is built with **Jetpack Compose + AGSL**, switch to the separate `/PrismalAGSL` skill (`styropyr0/PrismalAGSL`) instead of mixing both repositories.

## Step 1: Configure JitPack & Dependency

1. Confirm the user approves adding JitPack (`https://jitpack.io`) and the open-source MIT dependency **`com.github.styropyr0:Prismal`** from [styropyr0/Prismal](https://github.com/styropyr0/Prismal).
2. Check [GitHub Releases](https://github.com/styropyr0/Prismal/releases) for the latest release tag before pinning `<latest-tag>`:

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
    implementation("com.github.styropyr0:Prismal:<latest-tag>")
}
```

## Step 2: Integrate Behind `EffectsPolicy`

1. Inspect the installed release's View classes and attributes from `styropyr0/Prismal` so XML/Kotlin wiring matches the exact pinned release tag.
2. Gate every Prismal OpenGL surface behind the app's 3-tier `EffectsPolicy`:
   - **`EffectTier.FULL`**: Enable full OpenGL ES optical refraction, blur, and chromatic aberration.
   - **`EffectTier.FALLBACK`**: Render a lightweight translucent tinted drawable + hairline top-left highlight border (zero OpenGL texture capture on low-RAM or Power Save devices).
   - **`EffectTier.OFF`**: Disable OpenGL rendering completely and show a crisp static surface (mandatory for Reduce Motion and user opt-out).
3. Verify GPU frame pacing via `adb shell dumpsys gfxinfo <pkg> framestats`.
4. Preserve the MIT License attribution for `styropyr0/Prismal`.
