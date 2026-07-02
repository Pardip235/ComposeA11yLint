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

## Install

ComposeA11yLint is a **detekt ruleset** — it runs inside [detekt](https://detekt.dev), so you need
the detekt Gradle plugin applied. It targets **detekt 2.0** (plugin id `dev.detekt`); a detekt 1.x
setup (`io.gitlab.arturbosch.detekt`) can't load it.

Adding the ruleset is **additive** — it does not change any rules or reports you already run. In the
`build.gradle.kts` of the module you want analyzed (for an Android app, the **app module**):

```kotlin
plugins {
    // ...your existing plugins...
    id("dev.detekt") version "2.0.0-alpha.3"   // only if you don't already apply detekt
}

repositories {
    mavenCentral()                             // where the ruleset is published
}

dependencies {
    detektPlugins("io.github.pardip235:composea11ylint:0.1.0")
}
```

The rules are **off by default** (as all detekt custom rules are) — turn them on in your detekt
config. If you already have a `config/detekt.yml`, just add this block to it; otherwise create the
file:

```yaml
compose-a11y:
  MissingContentDescription:
    active: true
  TouchTargetSize:
    active: true
  ClickableWithoutRole:
    active: true
  CustomComponentMissingSemantics:
    active: true
  VisualHeadingWithoutHeading:
    active: true
  ColorContrast:
    active: true
```

Point detekt at your config (skip if it's already configured):

```kotlin
detekt {
    buildUponDefaultConfig = true                 // keep detekt's defaults; add ours on top
    config.setFrom("$rootDir/config/detekt.yml")  // can list several files
}
```

## Run it

```bash
./gradlew detekt
```

The ComposeA11yLint rules now run alongside whatever else your detekt setup already does. (On
Android you can also use `detektMain`; the plain `detekt` task analyzes `src/main/kotlin` regardless
of your AGP version.)

## Rules

| Rule | Flags | WCAG |
|---|---|---|
| MissingContentDescription | `Image`/`Icon` with empty or junk `contentDescription` | 1.1.1 |
| TouchTargetSize | Clickable smaller than 48dp | 2.5.8 |
| ClickableWithoutRole | `Modifier.clickable {}` with no role/label | 4.1.2 |
| CustomComponentMissingSemantics | Custom interactive composable, no semantics | 4.1.2 |
| VisualHeadingWithoutHeading | Heading-styled `Text` without `heading()` | 1.3.1 |
| ColorContrast | Literal foreground/background colors below the 4.5:1 ratio | 1.4.3 |

> **Precision first** — each rule fires only when the violation is statically determinable, so a few
> rock-solid rules beat many that misfire.

## Reports

Every `detekt` run prints a one-line **console summary** from ComposeA11yLint. To also write the
ruleset's own report files, map the report ids to output paths on the detekt tasks. This is
**additive** — it leaves detekt's built-in reports untouched:

```kotlin
tasks.withType<dev.detekt.gradle.Detekt>().configureEach {
    reports {
        custom {
            reportId = "composeA11yJson"                                     // stable JSON schema
            outputLocation.set(file("build/reports/detekt/composea11y.json"))
        }
        custom {
            reportId = "composeA11yMarkdown"                                 // grouped-by-file Markdown
            outputLocation.set(file("build/reports/detekt/composea11y.md"))
        }
    }
}
```

| Output | Where to find it | What it is |
|---|---|---|
| Console summary | stdout of the `detekt` task | `ComposeA11yLint: N issues across M files (h high, m medium, l low)` |
| `composeA11yJson` | `build/reports/detekt/composea11y.json` | Stable machine-readable schema — for CI, dashboards, other tools. |
| `composeA11yMarkdown` | `build/reports/detekt/composea11y.md` | Human-readable, grouped by file, with WCAG + detail columns. |

Paths are relative to the module you configured (for the app module → `app/build/reports/detekt/`).
The JSON schema is documented in [`CONTRIBUTING.md`](CONTRIBUTING.md).

### Optional: run only the accessibility rules

If you want a run that reports **only** ComposeA11yLint findings — nothing from detekt's built-in
rules — set `disableDefaultRuleSets = true` and (optionally) silence the built-in report formats.
This changes detekt's behavior for that module, so prefer a dedicated setup over a shared one:

```kotlin
detekt {
    disableDefaultRuleSets = true                 // load ONLY rulesets from detektPlugins (this one)
    buildUponDefaultConfig = true
    config.setFrom("$rootDir/config/detekt.yml")
}

tasks.withType<dev.detekt.gradle.Detekt>().configureEach {
    reports {
        // ...the two custom { } blocks from above...
        checkstyle.required.set(false)
        html.required.set(false)
        sarif.required.set(false)
        markdown.required.set(false)
    }
}
```

## Status

Published to Maven Central as `io.github.pardip235:composea11ylint`. All six rules and the
JSON / Markdown / console reports are implemented with unit tests.

## Build & test (contributors)

```bash
./gradlew :rules:test
```

The `:rules` module is a pure Kotlin/JVM detekt ruleset (no Android dependencies).

## Conformance (EN 301 549 / EAA)

A separate, free, open-source companion artifact turns the engine's findings into compliance
evidence for the European Accessibility Act:

```
io.github.pardip235:composea11ylint-conformance
```

Give it the `composeA11yJson` report and it generates an **EN 301 549 / WCAG 2.1 AA conformance
report**, a draft **Accessibility Statement**, and an **`.xlsx` audit tracker** — all locally, no
network. It reads only the JSON; it does not depend on the ruleset jar.

```bash
# after running detekt (which writes composea11y.json):
./gradlew :conformance:generateConformance \
    -Pfindings=app/build/reports/detekt/composea11y.json \
    -Pmeta=project-meta.json            # optional; placeholders used if omitted
```

> Automated static analysis is **partial evidence** — it covers only criteria a rule can check and
> never claims full conformance. Criteria without a rule are marked *Not assessed*; the generated
> Accessibility Statement is a **draft** for manual + legal review before publication.

### Compatibility

The engine and the conformance layer version and release **independently**. Their only contract is
the Findings JSON `schemaVersion`:

| Findings `schemaVersion` | Supported by `composea11ylint-conformance` |
|---|---|
| 1 | 0.1.0+ |

A conformance build reading a newer `schemaVersion` warns and still produces an honest report; it
never crashes. See [`RELEASING.md`](RELEASING.md) for the full contract.

## License

Apache-2.0.
