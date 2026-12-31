# Choosing an effect

Choose by the pixels the renderer can access. Respect explicit choices and reuse a compatible dependency already present in the project. Verify target support, SDK requirements and release compatibility before adding a library.

## Rendering choices

| Request | First approach | Constraint |
| --- | --- | --- |
| Simple sheen, rim, gradient or press highlight | Compose Brush, Canvas or drawWithCache | Cache geometry and brushes. A static highlight rarely needs a custom shader. |
| Metal, foil, ceramic or a custom procedural material | [AGSL recipes](../../agsl-materials/references/material-recipes.md) | Gate Android RuntimeShader on API 33 and the effects policy. Provide a simpler brush on older devices. |
| A lens affecting its own content | [Optical glass](../../agsl-materials/assets/optical-glass.agsl) with the rendered layer bound to its input | Sample in pixels and clamp the coordinates. Preserve premultiplied alpha. |
| A translucent control over moving content | A backdrop source plus one of the compatible guides below | Capture the underlying layer once. Keep the foreground label out of the blur. |
| Glass lettering | A text mask over a captured image or procedural color field | Derive highlights at the glyph edges. Flat black provides no detail to refract. |
| Rotary glow, tilt or a tactile click | [Dial lighting](../../wearos/references/wear-rotary-ambient.md) or [motion and haptics](../../sensor-kinetics/SKILL.md) | Reuse the control’s input handler. Stop idle work and release sensors on exit. |

## Specialist guides

| Host and goal | Read |
| --- | --- |
| Compose backdrop blur across scrolling content | [Haze](../../Haze/SKILL.md) |
| Compose blur or a Mirage effect | [Cloudy](../../Cloudy/SKILL.md) |
| Compose backdrop lens with vibrancy and edge distortion | [AndroidLiquidGlass](../../AndroidLiquidGlass/SKILL.md) |
| Frosted lenses in Compose or Compose Multiplatform | [Liquid](../../Liquid/SKILL.md) |
| Android Views or XML with OpenGL ES refraction | [Prismal](../../Prismal/SKILL.md) |
| Compose with optical refraction and Fresnel highlights | [PrismalAGSL](../../PrismalAGSL/SKILL.md) |
| Shared Compose Multiplatform shader pipeline | [ShaderX](../../ShaderX/SKILL.md) |

Use [ShaderBox](../../ShaderBox/SKILL.md) for visual research or [agsl-fun](../../agsl-fun/SKILL.md) to study ports. Both are reference projects. Follow their license guidance. A shader wrapper alone does not define the appearance of a material.

## Worked decisions

- **Titanium button, no extra dependencies.** Try a directional gradient and a thin highlight first. For visible machining grain, use the [titanium shader](../../agsl-materials/assets/brushed-titanium.agsl) on supported devices. Keep the label above the material. Remove motion and use a solid tonal fill when disabled.
- **Frosted navigation over a feed.** Check which layer contains the feed. Reuse an installed backdrop implementation when compatible. If dependencies are restricted and sampling is unavailable, use a legible tonal surface and describe the limitation. Blurring the navigation layer would soften its icons.
- **Colorful lettering on a black watch dial.** Supply a colored field under the glyph mask. Use a narrow rim and preserve the time as the primary reading. Keep a static high-contrast fallback for ambient mode and release motion listeners. Test the actual watch rendering environment before choosing an app-only API.
- **Existing XML player on older Android.** Preserve the View hierarchy. Check the OpenGL route only if the effect warrants its cost and external dependencies are allowed. Offer a static drawable when rendering support is unavailable.
