# Porting GLSL (Shadertoy) and SkSL to AGSL

AGSL (Android Graphics Shading Language, API 33+) is a dialect of Skia's SkSL. Use this checklist when adapting shaders from `shadertoy.com` or `shaders.skia.org`.

## Key Syntax Differences

| GLSL / Shadertoy | AGSL (Android `RuntimeShader`) | Notes |
| :--- | :--- | :--- |
| `void mainImage(out vec4 fragColor, in vec2 fragCoord)` | `half4 main(float2 fragCoord)` | Return value is the pixel color (`half4` preferred over `float4`). |
| `vec2`, `vec3`, `vec4` | `float2`, `float3`, `float4` or `half2`, `half3`, `half4` | Use `float2` for pixel coordinates and UVs; use `half`/`half4` for colors to save GPU registers and power. |
| `mat2`, `mat3` | `float2x2`, `float3x3` (or `half2x2`, `half3x3`) | Column-major matrix types. |
| `iResolution` | `uniform float2 uResolution;` | Must be passed from Kotlin via `setFloatUniform("uResolution", size.width, size.height)`. |
| `iTime` | `uniform float uTime;` | Pass elapsed seconds as `Float` (wrap modulo e.g. `628.3185f` to avoid precision drift after hours). |
| `sampler2D iChannel0` + `texture(iChannel0, uv)` | `uniform shader content;` + `content.eval(fragCoord)` | **Critical:** `eval()` takes **pixel coordinates**, not normalized `0..1` UVs! |
| Origin at **bottom-left** (`fragCoord.y = 0` at bottom) | Origin at **top-left** (`fragCoord.y = 0` at top) | Flip `uv.y = 1.0 - uv.y` only if an imported Shadertoy effect looks upside down. |
| `discard;` | Not supported | Return `half4(0.0)` (transparent premultiplied) instead. |
| `dFdx` / `dFdy` / `fwidth` | Not supported in AGSL | Compute analytical derivatives or smoothstep across pixel width (`1.0 / min(uResolution.x, uResolution.y)`). |
| `gl_FragCoord` | `fragCoord` parameter in `main(float2 fragCoord)` | Already in local composable pixel space. |

## Premultiplied Alpha Trap

AGSL `RuntimeShader` outputs **premultiplied alpha**.
- Returning `half4(1.0, 0.8, 0.4, 0.2)` is **invalid** (RGB exceeds alpha) and causes blown-out additive artifacts!
- Always return `half4(rgb * alpha, alpha)`.

## Performance Checklist Before Shipping

1. Replace any `for` loop with uniform bounds (`i < uCount`) with a small fixed constant bound or analytical formula.
2. Move invariant expressions (`sin(uTime)`, `cos(uAngle)`, normalized light vectors) to Kotlin uniforms when they do not depend on `fragCoord`.
3. Clamp `eval()` coordinates to `[0, uResolution - 1]` to prevent edge smear or sampling outside the layer.
4. Test the shader logic quickly in `https://shaders.skia.org` first — SkSL syntax matches AGSL almost 1:1.
