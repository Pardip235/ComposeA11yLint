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
.claude/skills/              # agent context: project, rule specs, token-efficient workflow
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

The authoritative spec for each rule's verdict logic lives in
`.claude/skills/compose-a11y-rules/SKILL.md`. Keep code and spec in lockstep.

## Findings JSON is a contract

`JsonReporter` emits a stable schema (see
`.claude/skills/project-context/references/findings-schema.md`). Make additive changes only; never
rename or repurpose a field. Breaking changes require bumping `schemaVersion`.

## Scope guardrails

Anything that smells like monetization (license keys, premium/conformance reports, cloud, billing,
formatted exports) is out of scope here — note it in `BACKLOG.md` instead. See
`.claude/skills/project-context/references/scope-guardrails.md`.
