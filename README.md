# ComposeA11yLint

**Catches Jetpack Compose accessibility issues in your code at build time — before you ever open the app.**

ComposeA11yLint is a free, open-source [detekt](https://detekt.dev) ruleset that statically analyzes
Jetpack Compose / Kotlin source for accessibility problems and maps each finding to a WCAG success
criterion. No device, no emulator, no runtime — issues surface in code review and CI. **Your source
never leaves your machine; zero network calls.**

## How this is different

| | Runtime tools (Accessibility Scanner, on-device TalkBack testing) | **ComposeA11yLint** |
|---|---|---|
| Stage | Runtime — running app, manual testing | **Build time — source code, automatic** |
| Mechanism | ADB / on-device overlays | **Static analysis of Compose source (AST)** |
| You learn of an issue | After build + deploy + manual navigation | **In code review / on every commit** |
| Needs a device | Yes | **No** |

It's **complementary** to runtime tools: ComposeA11yLint flags issues in code; on-device tools help
verify the fixes.

## Rules

| Rule | Flags | WCAG |
|---|---|---|
| MissingContentDescription | `Image`/`Icon` with empty or junk `contentDescription` | 1.1.1 |
| TouchTargetSize | Clickable smaller than 48dp | 2.5.8 |
| ClickableWithoutRole | `Modifier.clickable {}` with no role/label | 4.1.2 |
| CustomComponentMissingSemantics | Custom interactive composable, no semantics | 4.1.2 |
| VisualHeadingWithoutHeading | Heading-styled `Text` without `heading()` | 1.3.1 |

> All five rules ship now. **Precision first — each fires only when the violation is statically
> determinable, so a few rock-solid rules beat many that misfire.**

## Reports

ComposeA11yLint ships three detekt reports:

| Report | id | What it is |
|---|---|---|
| Findings JSON | `composeA11yJson` | The stable machine-readable schema (the contract other tools build on). |
| Markdown | `composeA11yMarkdown` | Human-readable, grouped by file, with WCAG + detail columns. |
| Console summary | — | One line printed after a run: `N issues across M files (h high, m medium, l low)`. |

Enable the file reports by mapping each report id to an output path in the detekt setup that
applies this ruleset, e.g. in the consuming module:

```kotlin
detekt {
    // applies the ComposeA11yLint ruleset via detektPlugins(project(":rules"))
}
tasks.withType<dev.detekt.gradle.Detekt>().configureEach {
    reports {
        custom { reportId = "composeA11yJson"; outputLocation.set(file("build/reports/a11y/findings.json")) }
        custom { reportId = "composeA11yMarkdown"; outputLocation.set(file("build/reports/a11y/findings.md")) }
    }
}
```

The JSON schema is defined by `JsonReporter` / `A11yReport` and documented in `CONTRIBUTING.md`.

## Status

Engine + reporter complete: all five rules and the JSON / Markdown / console reports are
implemented with unit tests. Next up — Gradle/Marketplace distribution.

## Build & test

```bash
./gradlew :rules:test
```

The `:rules` module is a pure Kotlin/JVM detekt ruleset (no Android dependencies).

## Roadmap interest

Want **EN 301 549 conformance reports** and an auto-generated Accessibility Statement for the
European Accessibility Act? ⭐ the repo or open an issue — it helps us gauge demand for the
compliance layer.

## License

Apache-2.0.
