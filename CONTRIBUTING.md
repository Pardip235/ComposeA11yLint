# Contributing to ComposeA11yLint

Thanks for helping make Jetpack Compose more accessible. This is a small, focused project — the
guiding principle is **precision over coverage**: a few rock-solid rules beat many that misfire,
because false positives are what get a dev tool uninstalled.

## Project layout

```
rules/                       # the detekt ruleset (pure Kotlin/JVM, no Android deps)
  src/main/kotlin/.../rules/  # one detekt Rule per file
  src/main/kotlin/.../report/ # findings model + JSON/Markdown/console reporters
  src/test/.../rules/         # one spec per rule
  src/test/resources/fixtures/# LoginScreen.kt (planted issues) + PrimaryButton.kt (clean)
config/detekt.yml            # enables the ruleset's rules
```

## Development workflow

1. Branch off `main`: `git checkout -b feat/<short-name>` (or `fix/`, `docs/`, `ci/`).
2. Make the change. Every rule lives in its own file and has its own test spec.
3. Run the tests: `./gradlew :rules:test`.
4. Open a PR against `main`. CI runs the same tests; the PR template has the checklist.

We use lightweight [Conventional Commits](https://www.conventionalcommits.org/): `feat:`, `fix:`,
`docs:`, `build:`, `ci:`, `refactor:`, `test:`, `chore:`.

## Writing a rule (the bar)

A rule must:

- **Fire only when the violation is statically determinable.** If a value is dynamic or reached
  through indirection you can't resolve from the AST, stay silent. A missed issue is far cheaper
  than a false positive.
- Have a unit test for the firing case **and** at least one should-NOT-fire (false-positive) case.
- Fire on the relevant construct in `LoginScreen.kt` and stay clean on `PrimaryButton.kt`.
- Be registered in `ComposeA11yRuleSetProvider`, added to `config/detekt.yml`, and given its
  WCAG criterion + severity in `RuleCatalog`.

Each rule's verdict logic is defined by its class and locked down by its test spec — keep the two
in lockstep, and document any non-obvious precision trade-off in the class KDoc.

## Findings JSON is a contract

`JsonReporter` emits a stable schema that downstream tools consume:

```json
{
  "schemaVersion": 1,
  "tool": "ComposeA11yLint",
  "summary": { "issues": 0, "files": 0, "high": 0, "medium": 0, "low": 0 },
  "findings": [
    { "rule": "MissingContentDescription", "file": "ui/LoginScreen.kt", "line": 36,
      "severity": "high", "wcag": "1.1.1", "message": "..." }
  ]
}
```

`severity` and `wcag` are fixed per rule in `RuleCatalog`. Make **additive** changes only; never
rename or repurpose a field. A breaking change requires bumping `schemaVersion`.

## Scope

Keep the ruleset focused on **static, build-time detection and reporting**. Larger directions
(other UI stacks like SwiftUI / React Native, runtime/emulator analysis, richer report formats,
additional rules) are tracked in `BACKLOG.md` rather than built ad hoc.
