# Architecture — engine, modules, reporter, fixtures

This is the technical layout for the this-week engine foundation. Keep it minimal and detekt-native.

## Module layout

The current repo is a standard Android app scaffold (`:app`, package `com.setertek.composea11ylint`). The analyzer is a separate Gradle module so it can be published independently of any sample app.

```
ComposeA11yLint/
├── app/                          # existing Android sample app (also a real-world test target)
├── rules/                        # detekt custom-rule module (the engine) — NEW
│   └── src/main/kotlin/com/setertek/composea11ylint/rules/
│       ├── ComposeA11yRuleSetProvider.kt   # registers all rules with detekt
│       ├── MissingContentDescription.kt
│       ├── TouchTargetSize.kt
│       ├── ClickableWithoutRole.kt
│       ├── CustomComponentMissingSemantics.kt
│       └── VisualHeadingWithoutHeading.kt   # rule 5, optional
│   └── src/test/kotlin/...                  # one test class per rule
├── reporter/                     # Findings JSON -> Markdown + console — NEW (can start inside rules/)
└── fixtures/                     # test fixtures every rule runs against — NEW
    ├── LoginScreen.kt            # planted-issue screen: every rule should FIRE
    └── PrimaryButton.kt          # clean component: rules should PASS
```

Keep `reporter/` tiny — it can live as a package inside `rules/` for week one and split later if needed. Don't over-engineer module boundaries this week.

## detekt wiring (the fast path)

- Add detekt + `detekt-api` to the `rules/` module. Implement `RuleSetProvider` returning a `RuleSet` of the rule classes.
- Each rule extends detekt's `Rule` and overrides the relevant `visit...` PSI callback (e.g. `visitCallExpression`) to pattern-match Compose constructs (`Image`, `Icon`, `Modifier.clickable`, `Modifier.size`, `semantics {}`, etc.).
- Register the ruleset via the standard detekt resource file: `rules/src/main/resources/META-INF/services/io.gitlab.arturbosch.detekt.api.RuleSetProvider`.
- Expose a Gradle wiring snippet in the README so users add the ruleset to their own `detekt { }` block. Publishing target: Gradle Plugin Portal and/or a tagged GitHub release. JetBrains Marketplace submission runs in parallel (2–4 day manual review — submit by Day 4, never gate launch on it).

You inherit AST traversal, config handling, CI report formats (sarif/xml/txt), and Gradle integration from detekt. Do not reimplement these.

## Rule implementation shape

Each rule is one class, independently testable, with a focused unit test using a fixture. Pattern:

1. Match the target call expression (e.g. an `Image(...)` call).
2. Inspect the argument / modifier chain statically.
3. If the accessibility condition is violated AND statically determinable, `report(CodeSmell(...))` with location.
4. If it cannot be determined statically (dynamic value, indirection), **do not report** — silence beats a false positive.

Rule verdict logic + good/bad examples live in the `compose-a11y-rules` skill, not here.

## Reporter

- Input: the stable Findings JSON (see `findings-schema.md`).
- Output 1 — console: a one-line summary, e.g. `ComposeA11yLint: 7 issues across 3 files (2 high, 4 medium, 1 low)`.
- Output 2 — Markdown report file: grouped by file, one table per file with columns `Line | Rule | Severity | WCAG | Element | Fix`. A short header with totals. No HTML/branding/PDF this week.
- Keep the reporter pure (JSON in, strings out) so it is trivially unit-testable and reusable by the future paid reporter.

## Fixtures & test strategy

- `LoginScreen.kt` is the planted-issue fixture — **every rule should fire on it.** Treat "all rules fire on LoginScreen, none misfire on PrimaryButton" as the green-bar definition.
- Add minimal per-rule snippet fixtures (a few lines each) for both the failing and passing case of that rule.
- Day 4: run the whole ruleset against a real open-source Compose app to shake out false positives, then tune. False positives are the #1 risk.

## Hard constraints

- Zero network calls. No telemetry. (JetBrains requires explicit opt-in consent for any telemetry — we ship none.)
- Source never leaves the machine; only derived findings exist, and they stay local this week.
- Stable findings schema — it is the contract the paid layer will reuse. Additive changes only.
