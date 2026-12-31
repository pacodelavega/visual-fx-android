# Third-Party Notices & Attributions

`visual-fx-android` does not fork, vendor, or redistribute source code or binaries from any third-party repository listed below. Each bundled skill integrates or references the corresponding upstream open-source project via its official distribution channel (Maven Central, JitPack, or upstream documentation) while preserving original names and attributions.

| Project | Repository | Author | Documentation / Site | License | Integration Type |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Haze** | [chrisbanes/haze](https://github.com/chrisbanes/haze) | [chrisbanes](https://github.com/chrisbanes) | [chrisbanes.github.io/haze](https://chrisbanes.github.io/haze/) | Apache-2.0 | Maven Central (`dev.chrisbanes.haze:*`) |
| **Cloudy** | [skydoves/Cloudy](https://github.com/skydoves/Cloudy) | [skydoves](https://github.com/skydoves) | [skydoves.github.io/Cloudy](https://skydoves.github.io/Cloudy/) | Apache-2.0 | Maven Central (`com.github.skydoves:cloudy`) |
| **AndroidLiquidGlass** | [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) | [Kyant0](https://github.com/Kyant0) | [kyant.gitbook.io/backdrop](https://kyant.gitbook.io/backdrop) | Apache-2.0 | Maven Central (`io.github.kyant0:backdrop`) |
| **Liquid** | [FletchMcKee/liquid](https://github.com/FletchMcKee/liquid) | [FletchMcKee](https://github.com/FletchMcKee) | [fletchmckee.github.io/liquid](https://fletchmckee.github.io/liquid/) | Apache-2.0 | Maven Central (`io.github.fletchmckee.liquid:liquid`) |
| **Prismal** | [styropyr0/Prismal](https://github.com/styropyr0/Prismal) | [styropyr0](https://github.com/styropyr0) | — | MIT | JitPack (`com.github.styropyr0:Prismal`) |
| **PrismalAGSL** | [styropyr0/PrismalAGSL](https://github.com/styropyr0/PrismalAGSL) | [styropyr0](https://github.com/styropyr0) | [styropyr0.github.io/PrismalAGSL](https://styropyr0.github.io/PrismalAGSL/) | MIT | JitPack (`com.github.styropyr0:PrismalAGSL`) |
| **ShaderX** | [Debanshu777/ShaderX](https://github.com/Debanshu777/ShaderX) | [Debanshu777](https://github.com/Debanshu777) | [debanshu777.github.io/ShaderX](https://debanshu777.github.io/ShaderX/) | Apache-2.0 | Maven Central (`io.github.debanshu777:shaderx`) |
| **ShaderBox** | [rmnkhr/shaderbox](https://github.com/rmnkhr/shaderbox) | [rmnkhr](https://github.com/rmnkhr) | — | No root `LICENSE` | Reference showcase only (no code copied) |
| **agsl-fun** | [jurajkusnier/agsl-fun](https://github.com/jurajkusnier/agsl-fun) | [jurajkusnier](https://github.com/jurajkusnier) | — | No root `LICENSE` | Reference sandbox only (no code copied) |

## Notes

- **Apache-2.0 & MIT libraries:** Users integrating these dependencies into their own Android / Compose Multiplatform apps should include the upstream copyright and license notices in their app's open-source acknowledgments screen as required by each license.
- **Repositories without a root `LICENSE` (`rmnkhr/shaderbox`, `jurajkusnier/agsl-fun`):** Referenced strictly as learning/pattern inspiration; do not copy or redistribute upstream source files without explicit permission from the respective authors.

## Adapted Reference Code

- **`skills/wearos/references/wear-m3-screen-skeleton.kt`** is adapted from the official [android/wear-os-samples](https://github.com/android/wear-os-samples) `ComposeStarter` sample — Copyright The Android Open Source Project, licensed under Apache-2.0. The Apache-2.0 attribution header is preserved in the file.
- **`skills/wearos/references/wear-ui-patterns.md`** is a pattern digest distilled (via a local LLM) from the UI layers of production Wear OS apps: Google samples, SimpleWear, Pocket Casts, Tasks.org, wear-m3-catalog, compose-wear-kit, WaterReminder, waterlogged, android/skills. It contains summarized rules and short illustrative snippets, not upstream source files. No corpus is bundled with or redistributed by this plugin; each upstream repository retains its own license. Consult each repository's license before copying its code into a product.
