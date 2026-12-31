---
name: agsl-materials
description: >-
  Write, optimize, and port AGSL RuntimeShader materials for Jetpack Compose (brushed metal,
  anisotropic foil, optical glass, matte enamel, Fresnel rim, subtle paper grain) with
  paired pre-API 33 Compose fallbacks and static GPU safety audits.
---

# AGSL Materials for Jetpack Compose

Build tactile, physical-grade AGSL fragment shaders that run smoothly on mobile GPUs without breaking older Android versions or triggering recompositions.

## Step 1: Select the Material & Compose Integration Mode

Read `references/material-recipes.md` for calibrated AGSL + fallback recipes:

- **Surface fill (`ShaderBrush` inside `Modifier.drawWithCache`)**: best for brushed titanium/aluminum backgrounds, subtle matte enamel depth, card backs, dial plates, and atmospheric dark surfaces.
- **Content overlay (`onDrawWithContent` + `drawRect(brush, blendMode = ...)`)**: best for anisotropic foil sheen, directional specular bands, micro-grain, and Fresnel rim lighting over artwork or cards.
- **Content distortion / refraction (`Modifier.graphicsLayer { renderEffect = RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect() }`)**: best for optical glass lenses, subtle liquid refraction, and chromatic edge dispersion.

## Step 2: Mandatory GPU & Compose Rules

1. **API 33 Guard + Fallback**:
   - Every `RuntimeShader` and `RenderEffect.createRuntimeShaderEffect` call MUST be guarded by `Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU` AND `policy.allowsAgsl`.
   - Always supply a `Tier 1 (FALLBACK)` implementation (`Brush.linearGradient` / `radialGradient` + `BlendMode.Screen` / hairline border) and a `Tier 0 (OFF)` static surface.
2. **Allocate Once, Update on Draw**:
   - Instantiate `RuntimeShader` and `ShaderBrush` once inside `remember` or `Modifier.drawWithCache`. Never allocate them inside `onDrawBehind`, `onDrawWithContent`, or a recomposing Composable body.
   - Pass dynamic inputs (`tilt`, `touch`, `time`, `rotary`) via lambdas (`() -> Float` or a mutable state holder read inside `graphicsLayer { ... }` / `onDrawWithContent`) so Compose triggers **zero recompositions per frame**.
3. **Fragment Shader Performance**:
   - Use `half` / `half2` / `half3` / `half4` for color math and alpha; keep `float` / `float2` for pixel coordinates (`fragCoord`) and resolution math.
   - Avoid dynamic loops (`for (int i = 0; i < n; i++)` with uniform bounds) and heavy nested branching (`if/else`). Prefer `smoothstep`, `mix`, `clamp`, `dot`, and `saturate`-equivalent `clamp(x, 0.0, 1.0)`.
   - Precompute constants (for example, `6.2831853` for `2*PI`) outside per-pixel math.
   - Keep noise/film-grain hashes branchless and lightweight; expose a `grainStrength` uniform (`0.0` disables noise cheaply).
4. **Preserve Shape & Alpha**:
   - Always clip the composable with its design shape (`Modifier.clip(shape)`) so foil, grain, and specular overlays respect rounded corners.
   - Respect premultiplied alpha when writing `RenderEffect` shaders: sample `half4 src = content.eval(fragCoord);` and preserve `src.a` (or multiply RGB by `src.a`) so transparent pixels do not turn opaque.

## Step 3: Porting from Shadertoy / SkSL

If adapting a GLSL snippet from Shadertoy or `shaders.skia.org`, read `references/glsl-to-agsl.md` to convert entry points, coordinate origin (`top-left` in AGSL vs `bottom-left` in Shadertoy), `texture()` -> `shader.eval()`, and `vec4` -> `half4`.

## Step 4: Run Static Audit

Before finishing, run the bundled static auditor on modified Kotlin/AGSL directories:

```bash
python scripts/audit_agsl.py <path-to-src>
```

Fix every `[ERROR]` finding and review every `[WARN]` finding before handing off.
