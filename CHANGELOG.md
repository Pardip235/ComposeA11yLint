# Changelog

All notable changes to this project are documented here. The format is based on
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- detekt ruleset module (`:rules`) built on detekt 2.0 (`dev.detekt`).
- Five accessibility rules, each fired only on statically determinable violations:
  - `MissingContentDescription` (WCAG 1.1.1)
  - `TouchTargetSize` (WCAG 2.5.8)
  - `ClickableWithoutRole` (WCAG 4.1.2)
  - `CustomComponentMissingSemantics` (WCAG 4.1.2)
  - `VisualHeadingWithoutHeading` (WCAG 1.3.1)
- Shared test fixtures (`LoginScreen.kt` with planted issues, `PrimaryButton.kt` clean) and a
  unit-test spec per rule.
- Reporter: stable Findings JSON (`schemaVersion` 1), grouped Markdown report, and a console
  summary — wired into detekt as `OutputReport`s and a `ConsoleReport`.
- CI (`:rules:test` on push/PR) and a tag-driven release workflow (Maven Central + GitHub Release).
- Contributor + release documentation and agent skills under `.claude/skills/`.

[Unreleased]: https://github.com/Pardip235/ComposeA11yLint/commits/main
