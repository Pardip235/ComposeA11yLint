# BACKLOG

Anything not in this week's scope lives here, not in the build. See
`.claude/skills/project-context/references/scope-guardrails.md` for the ships/deferred line.

## Rules (this week) — DONE
- [x] Rule 1 — MissingContentDescription: empty/junk `contentDescription` on `Image`/`Icon`.
- [x] Rule 2 — TouchTargetSize: `Modifier.size(<48.dp)` on a clickable, no min-size compensation.
- [x] Rule 3 — ClickableWithoutRole: `Modifier.clickable {}` with no Role and no label.
- [x] Rule 4 — CustomComponentMissingSemantics: custom interactive composable, no semantics/role.
- [x] Rule 5 — VisualHeadingWithoutHeading: heading-styled `Text` without `heading()`.

## Rule 1 enhancements (after the core 5 are solid)
- [ ] Flag `contentDescription = null` **only when the element is provably interactive**
      (e.g. inside `IconButton`, or carries `Modifier.clickable`). Kept out of v1 to stay
      high-precision; needs interaction-context detection.

## Reporter (this week, Day 3)
- [x] Reporter core (pure, tested): `report/` package — `A11yReport` model, `RuleCatalog`
      (ruleId → wcag/severity), `JsonReporter` (stable schema), `MarkdownReporter` (grouped by
      file), `ConsoleSummary`. Schema: `.claude/skills/project-context/references/findings-schema.md`.
- [x] Wire the reporter into detekt: `ComposeA11yJsonOutputReport` + `ComposeA11yMarkdownOutputReport`
      (OutputReport) and `ComposeA11yConsoleReport` (ConsoleReport), mapping `Detektion` issues →
      `A11yReport` via `DetektMapping.toA11yReport()`, registered via the `dev.detekt.api.OutputReport`
      and `dev.detekt.api.ConsoleReport` service files. README documents enabling them.

## Distribution (this week, Days 4–5)
- [ ] Publish Gradle plugin / tag GitHub release with an "add this to your build" snippet.
- [ ] Submit to JetBrains Marketplace (by Day 4; don't gate launch on review).

## Explicitly DEFERRED (do NOT build now — next phase)
- License keys / entitlement gating
- Premium / paid reports, EN 301 549 conformance report + Accessibility Statement
- Cloud dashboard, history, team features; payment / billing
- Formatted `.xlsx` / branded PDF output
- SwiftUI / React Native; runtime / emulator analysis
- More rules beyond the core 5 (error/state announcement, color-only signal, focus order,
  mergeDescendants grouping, live regions, Canvas semantics, list collectionInfo)
