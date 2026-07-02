# Changelog

All notable changes to this project are documented here. The format is based on
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- detekt ruleset module (`:rules`) built on detekt 2.0 (`dev.detekt`).
- Six accessibility rules, each fired only on statically determinable violations:
  - `MissingContentDescription` (WCAG 1.1.1)
  - `TouchTargetSize` (WCAG 2.5.8)
  - `ClickableWithoutRole` (WCAG 4.1.2)
  - `CustomComponentMissingSemantics` (WCAG 4.1.2)
  - `VisualHeadingWithoutHeading` (WCAG 1.3.1)
  - `ColorContrast` (WCAG 1.4.3) — literal foreground/background colors below 4.5:1
- Shared test fixtures (`LoginScreen.kt` with planted issues, `PrimaryButton.kt` clean) and a
  unit-test spec per rule.
- Reporter: stable Findings JSON (`schemaVersion` 1), grouped Markdown report, and a console
  summary — wired into detekt as `OutputReport`s and a `ConsoleReport`.
- **New module `:conformance`** (`io.github.pardip235:composea11ylint-conformance`) — free,
  open-source EN 301 549 / EAA layer: WCAG↔EN clause map, conformance report + draft Accessibility
  Statement generator, `.xlsx` audit tracker, and history/trend snapshots. Reads the Findings JSON
  only (no dependency on the ruleset jar). A dormant feature-gate seam allows a future paid tier
  (monetization OFF by default). CLI + Gradle tasks (`generateConformance`, `snapshotConformance`).
- CI now builds and tests **both** modules; release workflow publishes per module via prefixed tags
  (`rules-v*`, `conformance-v*`) and verifies the tag matches the module's build version.
- `schemaVersion` compatibility contract between the engine and the conformance layer, documented in
  `README.md` and `RELEASING.md` and enforced with a soft runtime warning.

### Fixed
- `VisualHeadingWithoutHeading`: no longer misfires on non-heading expressive typography tokens
  (e.g. `titleLargeEmphasized`) via a whole-word match.
- `MissingContentDescription`: tightened the junk-label heuristic so a real label that merely starts
  with a resource-id prefix (e.g. "Icon-based navigation") is not flagged.
- Conformance report: non-conformance findings now sort numerically by line (was lexicographic).
- Conformance JSON loading (`Findings`, `ClauseMap`, `ProjectMeta`) is null-hardened against Gson's
  Unsafe instantiation, so partial/hand-edited JSON degrades to safe defaults instead of an NPE.

[Unreleased]: https://github.com/Pardip235/ComposeA11yLint/commits/main
