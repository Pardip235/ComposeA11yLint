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
- CI builds and tests the `:rules` module; release workflow publishes the engine via `v*` tags.
- `schemaVersion` compatibility contract for downstream consumers of the Findings JSON, documented
  in `README.md` and `RELEASING.md`.

### Changed
- The EN 301 549 / EAA conformance layer has been split into its own repository
  (github.com/Pardip235/composea11ylint-conformance) and is no longer part of this repo. It still
  reads this engine's `composeA11yJson` findings and releases independently.

### Fixed
- `VisualHeadingWithoutHeading`: no longer misfires on non-heading expressive typography tokens
  (e.g. `titleLargeEmphasized`) via a whole-word match.
- `MissingContentDescription`: tightened the junk-label heuristic so a real label that merely starts
  with a resource-id prefix (e.g. "Icon-based navigation") is not flagged.

[Unreleased]: https://github.com/Pardip235/ComposeA11yLint/commits/main
