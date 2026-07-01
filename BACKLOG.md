# Backlog

Work that is intentionally out of the current scope. Keeping it here (instead of building it ad hoc)
protects the focus on precise, static, build-time detection. See `CONTRIBUTING.md` → Scope.

## Rules — done
- [x] Rule 1 — MissingContentDescription: empty/junk `contentDescription` on `Image`/`Icon` (WCAG 1.1.1).
- [x] Rule 2 — TouchTargetSize: `Modifier.size(<48.dp)` on a clickable, no min-size compensation (2.5.8).
- [x] Rule 3 — ClickableWithoutRole: `Modifier.clickable {}` with no Role and no label (4.1.2).
- [x] Rule 4 — CustomComponentMissingSemantics: custom interactive composable, no semantics/role (4.1.2).
- [x] Rule 5 — VisualHeadingWithoutHeading: heading-styled `Text` without `heading()` (1.3.1).

## Reporter — done
- [x] Reporter core (pure, tested): `report/` package — `A11yReport` model, `RuleCatalog`
      (ruleId → wcag/severity), `JsonReporter` (stable schema), `MarkdownReporter`, `ConsoleSummary`.
- [x] Wire into detekt: `ComposeA11yJsonOutputReport` + `ComposeA11yMarkdownOutputReport`
      (`OutputReport`) and `ComposeA11yConsoleReport` (`ConsoleReport`), mapping `Detektion` issues →
      `A11yReport`, registered via the detekt service files. README documents enabling them.

## Next
- [ ] Publish the ruleset (Maven Central) and tag a GitHub release — see `RELEASING.md`.
- [ ] Rule 1 enhancement: flag `contentDescription = null` **only when the element is provably
      interactive** (e.g. inside `IconButton`, or carries `Modifier.clickable`). Needs
      interaction-context detection; kept out of v1 to stay high-precision.

## Out of scope (tracked, not planned for now)
- Additional detection rules beyond the core five (error/state announcement, color-only signal,
  focus order, `mergeDescendants` grouping, live regions, `Canvas` semantics, list `collectionInfo`).
- Other UI stacks: SwiftUI, React Native.
- Runtime / emulator analysis (this project is static, build-time only).
- Richer report/export formats.
