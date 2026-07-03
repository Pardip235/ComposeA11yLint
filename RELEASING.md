# Release procedure

ComposeA11yLint publishes a single artifact, `io.github.pardip235:composea11ylint`, to Maven Central,
with a matching GitHub Release that attaches the built jar.

## Versioning

Semantic Versioning (`MAJOR.MINOR.PATCH`); the version lives in `rules/build.gradle.kts`.

- `PATCH` — rule false-positive fixes, docs, internal changes.
- `MINOR` — new rules, new report output, additive Findings-JSON fields.
- `MAJOR` — a breaking Findings JSON change (also bump `schemaVersion`) or removing/renaming a rule id.

Pre-1.0 (`0.x`): treat `MINOR` as potentially breaking until 1.0.

The `composeA11yJson` report carries a `schemaVersion` (currently **1**) so downstream tooling can
rely on a stable shape. Additive fields keep the same version; a breaking change bumps both `MAJOR`
and `schemaVersion`.

## Branch & tag strategy

`main` is always releasable; work lands via PRs that pass CI. A release is cut by tagging a commit on
`main` with a semver tag (`vMAJOR.MINOR.PATCH`, e.g. `v0.2.0`). Pushing the tag triggers
`.github/workflows/release.yml`, which tests, builds, publishes to Maven Central, and creates the
GitHub Release.

## Cutting a release

1. Ensure `main` is green and `CHANGELOG.md` has the changes under **Unreleased**.
2. Move the Unreleased entries under a new `## [x.y.z] - YYYY-MM-DD` heading.
3. Bump `version` in `rules/build.gradle.kts` to match the tag; merge via PR.
4. Tag and push:
   ```bash
   git checkout main && git pull
   git tag v0.2.0 && git push origin v0.2.0
   ```
5. The Release workflow runs the tests, builds the jar, publishes to Maven Central, and creates the
   GitHub Release with generated notes. Verify the artifact appears on Maven Central (sync can take a
   few minutes).

## Local check

```bash
./gradlew :rules:test
```

## Rollback

Published Maven Central versions are immutable. If a release is broken, publish a new patch
(`x.y.z+1`) with the fix.
