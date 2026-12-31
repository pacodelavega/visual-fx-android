---
name: agsl-fun
description: >-
  Reference and adapt AGSL RuntimeShader experiments and GLSL-to-AGSL Jetpack
  Compose patterns inspired by the open-source jurajkusnier/agsl-fun repository
  with EffectsPolicy pre-API 33 fallbacks, zero recompositions, and GPU safety audits.
---

# agsl-fun (`jurajkusnier/agsl-fun`)

> **Open-source repository:** [jurajkusnier/agsl-fun](https://github.com/jurajkusnier/agsl-fun) by [jurajkusnier](https://github.com/jurajkusnier) (AGSL + Jetpack Compose experiments & Shadertoy-to-AGSL sandbox — **not** a Maven library)

## Mandatory Invocation Notice

When this command is invoked, explicitly announce the upstream reference with clickable links:
> Using [jurajkusnier/agsl-fun](https://github.com/jurajkusnier/agsl-fun) by [jurajkusnier](https://github.com/jurajkusnier)

Use this command when the user wants to apply AGSL `RuntimeShader` patterns for Jetpack Compose (shader-filled text, image filters, custom canvas effects, and GLSL/Shadertoy ports) inspired by **`jurajkusnier/agsl-fun`**.

## Step 1: License & Scope Check (Mandatory)

- `jurajkusnier/agsl-fun` is an educational/companion sandbox repository rather than a Maven dependency.
- **License notice:** As verified against the repository root, `jurajkusnier/agsl-fun` does not publish a standard root `LICENSE` file.
  - Do **not** copy code verbatim into commercial or public projects without checking upstream licensing or getting author permission.
  - Use the patterns from `jurajkusnier/agsl-fun` (applying `RuntimeShader` via `ShaderBrush`, `RenderEffect`, and Compose modifiers) to write clean project-specific shaders.

## Step 2: Port & Harden AGSL Experiments

When building an `agsl-fun`-style shader (or porting a Shadertoy/SkSL experiment to Compose):

1. Consult `skills/agsl-materials/references/glsl-to-agsl.md` for exact GLSL → AGSL conversions:
   - `half4 main(float2 fragCoord)` instead of `mainImage(...)`
   - `half3` / `half4` for colors, `float2` for pixel coordinates
   - `uniform shader content;` + `content.eval(pixelCoord)` (pixel coordinates, clamped to `[0, uResolution - 1]`)
   - Premultiplied alpha outputs (`half4(rgb * a, a)`)
   - No `discard`, `dFdx`, `dFdy`, or `fwidth`
2. **Gate behind 3-tier `EffectsPolicy`**:
   - `EffectTier.FULL`: `Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && policy.allowsAgsl`, with `RuntimeShader` and `ShaderBrush` cached in `remember` or `Modifier.drawWithCache`.
   - `EffectTier.FALLBACK`: Pure Compose `Brush` / `ColorFilter` / static styling for API < 33, low-RAM, and Power Save.
   - `EffectTier.OFF`: Clean static rendering with zero frame loops for Reduce Motion, Wear OS Ambient Mode, or user opt-out.
3. **Zero Recompositions**: Update `uTime`, touch, or tilt uniforms only inside draw-phase lambdas or `Modifier.graphicsLayer { ... }`.

## Step 3: Prototype & Audit

1. Prototype tricky shader math quickly in `https://shaders.skia.org` (SkSL matches AGSL closely).
2. Run the static safety auditor before finishing:

```bash
python skills/agsl-materials/scripts/audit_agsl.py <path-to-src>
```
