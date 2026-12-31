<p align="center"><img src="assets/logo.svg" width="88" height="88" alt=""></p>

# Visual FX for Android

Use **15 agent skills** to build adaptive Android and Wear OS screens, choose a rendering technique, implement visual effects and review them on a device.

Start with [android-ui](skills/android-ui/SKILL.md) for a phone or tablet screen, [wearos](skills/wearos/SKILL.md) for a round watch, or [visual-fx](skills/visual-fx/SKILL.md) when you know how an effect should look and want the agent to choose the implementation.

The repository includes **five shader sources**, **four Kotlin templates**, a Python audit tool, two rule files and a review agent. You can use the [source files](#shaders-and-compose) directly in an Android project without installing an AI tool.

[Codex](#codex) · [Claude Code](#claude-code) · [Antigravity](#antigravity-gemini) · [Skills](#skill-index) · [Audit](#check-your-code)

## Installation

Choose one method for your assistant. Keep the directory structure intact so that the skills can find their references, rules and assets.

### Codex

From the root of your Android project, clone into the [project skills directory](https://learn.chatgpt.com/docs/build-skills). This command works in PowerShell, Bash and zsh.

```sh
git clone https://github.com/pacodelavega/visual-fx-android.git .agents/skills/visual-fx-android
```

For personal use across projects, clone into `~/.agents/skills/visual-fx-android` instead. Keep a single installation. A pre-existing standalone `wearos` skill can appear alongside the bundled version.

Open the project in Codex. In the CLI, type `/skills` or `$` and select the entry under `visual-fx-android`. Restart Codex if discovery needs a refresh. Try this prompt with the bundled skill selected.

```text
$visual-fx-android:android-ui Build a Material 3 Expressive settings screen.
Keep the same settings selected when switching from a phone to a two-pane layout.
```

Update the project installation with `git -C .agents/skills/visual-fx-android pull --ff-only`. The clone is a nested Git repository. Keep it out of the parent commit unless you intend to use a submodule.

### Claude Code

Install from GitHub in Claude Code 2.1.275 or later.

```text
/plugin install visual-fx-android --marketplace pacodelavega/visual-fx-android
```

For a single session, clone once outside your app. From the app directory, load the [local plugin](https://code.claude.com/docs/en/plugins/create) from the clone.

```sh
git clone https://github.com/pacodelavega/visual-fx-android.git ../visual-fx-android
claude --plugin-dir ../visual-fx-android
```

Inside Claude Code, run a namespaced command.

```text
/visual-fx-android:visual-fx Give the toolbar a frosted glass surface over the feed.
Choose a compatible implementation, keep icons sharp and show the fallback on API 30.
```

For the local method, pass the same `--plugin-dir` flag on subsequent launches. To update the clone, run `git -C ../visual-fx-android pull --ff-only`.

### Antigravity (Gemini)

Install with the Antigravity CLI.

```sh
agy plugin install https://github.com/pacodelavega/visual-fx-android
agy plugin list
```

For a local checkout, run `agy plugin validate --strict .` and `agy plugin install .` from its root. Start a new session and try the watch workflow.

```text
/wearos Review the dial in idle, active and ambient states.
Check rotary focus, clipping, haptic detents and sensor shutdown. Report findings only.
```

## Examples by client

| Task | Codex | Claude Code | Antigravity |
| --- | --- | --- | --- |
| Phone, tablet or foldable | `$visual-fx-android:android-ui` | `/visual-fx-android:android-ui` | `/android-ui` |
| Watch screen or dial | `$visual-fx-android:wearos` | `/visual-fx-android:wearos` | `/wearos` |
| Choose and implement an effect | `$visual-fx-android:visual-fx` | `/visual-fx-android:visual-fx` | `/visual-fx` |

For a combined request, start with the screen skill and describe the effect in the same prompt. For example, ask for a tablet music library with list and detail panes, a metallic play button, and no new dependencies. The [selection guide](skills/visual-fx/references/selection.md) covers native drawing, custom shaders and library integrations.

## Skill index

Start with the task you need. Use the names below in your client’s skill picker. Library skills preserve upstream capitalization. Standalone validators that require lowercase identifiers can flag eight names.

| Skill | When to use it |
| --- | --- |
| [android-ui](skills/android-ui/SKILL.md) | Build and review adaptive Material 3 Expressive layouts, navigation, controls and accessibility for phones, tablets and foldables. |
| [visual-fx](skills/visual-fx/SKILL.md) | Choose a material, renderer and compatible fallback, then implement and verify the effect. |
| [agsl-fx-architecture](skills/agsl-fx-architecture/SKILL.md) | Choose between GPU effects, Compose fallbacks and static rendering. |
| [agsl-materials](skills/agsl-materials/SKILL.md) | Write AGSL, port GLSL, wire uniforms and audit rendering code. |
| [sensor-kinetics](skills/sensor-kinetics/SKILL.md) | Calibrate tilt, filter movement, manage listeners and add haptic feedback. |
| [wearos](skills/wearos/SKILL.md) | Design, build and review round screens with Wear Compose Material 3 Expressive. Covers lists, pickers, switches, edge actions, rotary input, dial lighting and ambient mode. |

The watch workflow uses [Wear Compose Material 3](https://developer.android.com/codelabs/compose-for-wear-os) (`androidx.wear.compose.material3`). Phone and tablet screens use [Material 3 in Compose](https://developer.android.com/develop/ui/compose/designsystems/material3) (`androidx.compose.material3`). Expressive APIs depend on the project’s resolved library versions.

### Library guides and examples

Each skill covers one upstream project. The guides link to the original projects and explain integration. Third-party binaries and source repositories are distributed separately.

| Skill | Focus |
| --- | --- |
| [Haze](skills/Haze/SKILL.md) | Backdrop blur and translucent surfaces |
| [Cloudy](skills/Cloudy/SKILL.md) | Blur, liquid glass and Mirage |
| [AndroidLiquidGlass](skills/AndroidLiquidGlass/SKILL.md) | Lens distortion, edge refraction and vibrancy |
| [Liquid](skills/Liquid/SKILL.md) | Frosted glass in Compose and Compose Multiplatform |
| [Prismal](skills/Prismal/SKILL.md) | OpenGL ES refraction in Android Views |
| [PrismalAGSL](skills/PrismalAGSL/SKILL.md) | Refraction and Fresnel highlights in Compose |
| [ShaderX](skills/ShaderX/SKILL.md) | AGSL and SkSL in Compose Multiplatform |
| [ShaderBox](skills/ShaderBox/SKILL.md) | Study shader examples and Compose rendering patterns |
| [agsl-fun](skills/agsl-fun/SKILL.md) | Study shader ports and experiments |

## Shaders and Compose

| Source | Integration |
| --- | --- |
| [Foil](skills/agsl-materials/assets/foil.agsl) | Draw a directional highlight over content using the [Compose overlay example](skills/agsl-materials/references/material-recipes.md). |
| [Brushed titanium](skills/agsl-materials/assets/brushed-titanium.agsl) | Fill a surface with metal grain and tilt-driven lighting. |
| [Optical glass](skills/agsl-materials/assets/optical-glass.agsl) | Bind the input shader as `content` in a runtime shader render effect. |
| [Ceramic](skills/agsl-materials/assets/ceramic.agsl) | Set the light center and two colors for a matte radial fill. |
| [Bezel](skills/wearos/assets/bezel.agsl) | Drive the highlight with the [rotary example](skills/wearos/references/wear-rotary-ambient.md). |

1. Adapt [EffectsPolicy](skills/agsl-fx-architecture/references/effects-policy.kt) to the app’s settings. Gate `RuntimeShader` on API 33 or later. Cache the shader, set resolution in pixels and update motion uniforms during drawing.
2. Use the [material recipes](skills/agsl-materials/references/material-recipes.md) for lower API levels and power saving. Keep ambient watch screens static and release motion sensors.
3. For motion and vibration, adapt the [tilt controller and haptics](skills/sensor-kinetics/references/tilt-sensor-controller.kt). Declare `android.permission.VIBRATE` if you use vibration. Check sensor availability and test haptics on hardware.
4. For watch layouts, start with the [Wear M3 screen](skills/wearos/references/wear-m3-screen-skeleton.kt), [component guide](skills/wearos/references/component-mapping.md) and [screen patterns](skills/wearos/references/wear-ui-patterns.md). Replace sample callbacks, strings and package names. Compile against your project’s dependency versions.
5. For phones and tablets, adapt [AdaptiveSettings.kt](skills/android-ui/references/AdaptiveSettings.kt) and the [screen patterns](skills/android-ui/references/screen-patterns.md). The example uses stable Material 3 components and takes its theme, layout decision, localized copy and setting values from the host.

## Check your code

Run the audit from the repository root with Python 3.10+ and the standard library. The first command checks the bundled sources. Replace the path in the second command with your app’s source directory.

```sh
python skills/agsl-materials/scripts/audit_agsl.py skills --strict
python skills/agsl-materials/scripts/audit_agsl.py path/to/app/src --strict
```

The audit looks for missing API guards, uncached shaders, suspect AGSL constructs and sensor lifecycle issues. Strict mode fails on warnings too. Compile the app and check the actual rendering, frame timing, rotary input and ambient transitions separately.

Antigravity includes a [read-only review agent](agents/agsl-fx-reviewer.md). In other clients, use its checklist alongside the [effects rules](rules/visual-fx-guardrails.md) and [Wear OS rules](rules/wearos.md). Agent tools and automatic rule loading depend on the host.

## License

[Apache 2.0](LICENSE) · [Third-party notices and credits](THIRD_PARTY_NOTICES.md)

Independent community project by [pacodelavega](https://github.com/pacodelavega). Android and Wear OS are trademarks of Google LLC.
