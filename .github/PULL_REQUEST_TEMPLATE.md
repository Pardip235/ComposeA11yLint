## What & why

<!-- What does this PR change, and why? Link any issue. -->

## Type of change

- [ ] New rule
- [ ] Rule fix / false-positive tuning
- [ ] Reporter / output
- [ ] Build / CI / release
- [ ] Docs / skills

## Checklist

- [ ] `./gradlew :rules:test` passes locally
- [ ] New/changed rule has unit tests, including a **false-positive** (should-NOT-fire) case
- [ ] Rule fires on the `LoginScreen.kt` fixture and stays clean on `PrimaryButton.kt`
- [ ] `RuleCatalog` + `config/detekt.yml` updated if a rule was added/renamed
- [ ] Findings JSON schema unchanged, or `schemaVersion` bumped and the schema doc updated
- [ ] No source ever leaves the machine; zero network calls added
- [ ] CHANGELOG.md updated under "Unreleased"

## Notes for reviewers

<!-- Anything specific to look at: precision trade-offs, edge cases, etc. -->
