---
name: visual-fx
description: >-
  Turn a visual effect request into a rendering approach and implement or review it on
  Android, Wear OS or Compose Multiplatform. Use when choosing how to create glass,
  blur, metal, foil, highlights, distortion, parallax, tilt or haptics, especially when
  the user describes a look without naming a library. Skip ordinary screen layout.
---

# Visual effects

Start with the requested outcome. Carry the task through implementation and verification when the user asks for an effect. For advice, comparisons or reviews, stay within that scope.

## Identify what must change

1. Inspect the target module, rendering stack, supported APIs, existing libraries, theme and any effect settings. Check the [effects rules](../../rules/visual-fx-guardrails.md). Keep project restrictions and approved dependencies in force.
2. Identify the target shape, source pixels, light direction, interaction, idle state and performance constraints. Distinguish an opaque material, an overlay, distortion of the element itself and refraction of the scene behind it.
3. Choose the simplest compatible approach from the [selection guide](references/selection.md). Reuse existing capabilities. If a library was explicitly requested, verify compatibility and follow its skill. Explain a conflict before substituting a technology.
4. State the chosen method and fallback briefly, then do the work. Read only the specialist instructions needed for that decision. Reuse an existing decision when returning from another skill. Resolve links from this skill directory when the host cannot invoke another skill by name.

## Build the effect

- Use standard Compose drawing for simple gradients, edge strokes and highlights. Use [agsl-materials](../agsl-materials/SKILL.md) for a custom shader. For third-party integration, choose one compatible library guide and follow its attribution and dependency instructions. Verify the resolved APIs against upstream documentation.
- Apply [agsl-fx-architecture](../agsl-fx-architecture/SKILL.md) to runtime effects. Use the existing settings and lifecycle. Keep static content available when motion or effects are disabled. Re-evaluate the policy when power, accessibility or ambient state changes.
- Add [sensor-kinetics](../sensor-kinetics/SKILL.md) only for requested motion or haptics. Observe touch without consuming gestures needed for taps or scrolling. Clear decorative state on release, cancellation, disposal or effect shutdown. Keep user input independent of decorative effects. Use [wearos](../wearos/SKILL.md) for round displays and [android-ui](../android-ui/SKILL.md) for phone or tablet layout changes. Keep this rendering decision when following a layout guide.
- Keep text and controls legible at the brightest and darkest points. Clip to the actual shape. Avoid capturing the effect into its own input. Allocate expensive objects outside per-frame drawing and read fast-changing values during draw or layer updates.

## Verify and report

Run the [audit script](../agsl-materials/scripts/audit_agsl.py) with the affected Kotlin or AGSL source path and `--strict`. Review findings in context. For other stacks, use their build and rendering checks. Compile the target, execute the actual effect, and inspect matching frames with effects on, reduced and off. Check lifecycle transitions, frame timing and idle work where possible.

For a comparison, keep geometry, content, camera, inputs and timing constant. Label each output with the actual renderer, version and device. An illustration, static audit or successful shader compilation alone cannot establish runtime appearance. Report unsupported paths and missing measurements.
