---
name: ShaderBox
description: >-
  Reference and adapt AGSL Jetpack Compose shader effects inspired by the
  open-source rmnkhr/shaderbox showcase repository with strict EffectsPolicy
  pre-API 33 fallbacks, zero-recomposition Compose wiring, and static GPU audits.
---

# ShaderBox (`rmnkhr/shaderbox`)

> **Open-source repository:** [rmnkhr/shaderbox](https://github.com/rmnkhr/shaderbox) by [rmnkhr](https://github.com/rmnkhr) (AGSL + Jetpack Compose showcase gallery — **not** a Maven library)

## Mandatory Invocation Notice

When this command is invoked, explicitly announce the upstream reference with clickable links:
> Using [rmnkhr/shaderbox](https://github.com/rmnkhr/shaderbox) by [rmnkhr](https://github.com/rmnkhr)

Use this command when the user wants to explore, study, or build dynamic Jetpack Compose AGSL visual effects inspired by the **`rmnkhr/shaderbox`** repository.

## Step 1: License & Scope Check (Mandatory)

- `rmnkhr/shaderbox` is a standalone Android/Compose showcase project rather than a published Gradle artifact.
- **License notice:** As verified against the repository root, `rmnkhr/shaderbox` does not publish a standard root `LICENSE` file (such as MIT or Apache-2.0).
  - Do **not** copy-paste shader files verbatim into commercial or public projects without first checking whether the upstream repo has added a license or obtaining permission from the author.
  - Use `rmnkhr/shaderbox` as an architectural/visual reference and author clean, self-contained AGSL implementations tailored to the user's design tokens.

## Step 2: Productionize Gallery Shaders for Real Apps

Showcase gallery demos often omit production guards. When adapting a ShaderBox-style effect into an app:

1. **Wrap in 3-tier `EffectsPolicy`**:
   - `EffectTier.FULL` (API 33+): Run `RuntimeShader` cached in `remember` or `Modifier.drawWithCache`.
   - `EffectTier.FALLBACK` (API < 33 / low-RAM / Power Save): Replace with pure-Compose `Brush` gradients / `drawWithCache` vector layers.
   - `EffectTier.OFF` (user toggle OFF / Reduce Motion / Wear OS Ambient): Disable animations and shaders completely; render a clean static surface.
2. **Eliminate Per-Frame Recompositions**:
   - Read animated `uTime` or pointer/sensor uniforms strictly inside `Modifier.graphicsLayer { ... }` or `onDrawBehind` / `onDrawWithContent`, never directly in a Composable body.
   - Wrap elapsed time (`uTime % 628.3185f`) to prevent floating-point drift on long-lived screens.
3. **Optimize AGSL for Mobile GPUs**:
   - Use `half` / `half4` for color math and premultiplied alpha (`half4(rgb * alpha, alpha)`).
   - Remove uniform-bounded `for` loops and replace them with fixed small bounds or analytical math.
   - Apply `Modifier.clip(shape)` so rounded corners stay crisp.

## Step 3: Audit Before Shipping

Run the bundled static auditor on the modified source directory:

```bash
python skills/agsl-materials/scripts/audit_agsl.py <path-to-src>
```

Resolve all `[ERROR]` findings and review all `[WARN]` findings.
