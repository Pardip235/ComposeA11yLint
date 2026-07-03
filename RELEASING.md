# Release strategy & procedure

ComposeA11yLint ships a **single artifact** on **Maven Central**, with a matching **GitHub Release**
that attaches the built jar:

| Module | Coordinates | What it is |
|---|---|---|
| `:rules` | `io.github.pardip235:composea11ylint` | The detekt ruleset (the engine). |

It lives under the verified namespace `io.github.pardip235`.

## Versioning

- **Semantic Versioning** (`MAJOR.MINOR.PATCH`).
- The version lives in the module's build file: `rules/build.gradle.kts`.
- `PATCH` — rule false-positive fixes, docs, internal changes.
- `MINOR` — new rules, new report output, **additive** Findings-JSON fields.
- `MAJOR` — a breaking Findings JSON change (also bump `schemaVersion`) or removing/renaming a rule id.
- Pre-1.0 (`0.x`): treat `MINOR` as potentially breaking until 1.0.

### Findings schemaVersion — the engine's side of the data contract

The engine emits `findings.json` (the `composeA11yJson` report) with a `schemaVersion` (currently
**1**). This is a compatibility contract with external consumers of the JSON — notably the separate
[conformance layer](https://github.com/Pardip235/composea11ylint-conformance), which declares the
schema it understands and warns (without crashing) if it reads a newer one.

- **Additive** engine fields → engine `MINOR`, same `schemaVersion`; no consumer change needed.
- **Breaking** engine schema change → engine `MAJOR` **and** bump `schemaVersion`; downstream
  consumers then release a matching version that raises the schema they support.

Keep the `schemaVersion` table in `README.md` in sync when this changes.

## Branch & tag strategy

- `main` is always releasable; all work lands via PRs that pass CI (`:rules` build & test).
- A release is cut by tagging a commit on `main` with a **semver** tag:
  - `vMAJOR.MINOR.PATCH` → releases the engine (e.g. `v0.2.0`)
- Pushing the tag triggers `.github/workflows/release.yml`, which tests, builds, publishes to
  Maven Central (if secrets are present), and creates the GitHub Release.

## One-time setup (before the first release)

1. **Central Portal account** at https://central.sonatype.com. Verify the namespace
   `io.github.pardip235` — the `io.github.<user>` namespace is verified automatically against the
   GitHub account `Pardip235`, so no DNS is required.
2. **GPG signing key** (Maven Central requires signed artifacts). Run the helper, which creates the
   key, uploads the public half, and prints the secret values:
   ```bash
   bash scripts/setup-gpg-signing.sh
   ```
3. **GitHub Actions secrets** (repo → Settings → Secrets and variables → Actions):
   - `MAVEN_CENTRAL_USERNAME` / `MAVEN_CENTRAL_PASSWORD` — the Central Portal **user token**
     (Portal → Account → Generate User Token), not your login.
   - `SIGNING_KEY` — the ASCII-armored GPG private key (contents of `private.asc`).
   - `SIGNING_PASSWORD` — the key passphrase.

   `release.yml` maps these to the Gradle properties the publish plugin expects
   (`ORG_GRADLE_PROJECT_mavenCentralUsername`, `…signingInMemoryKey`, etc.), so local
   `./gradlew :rules:test` never needs any of them.

The module publishes via the `com.vanniktech.maven.publish` plugin (in `rules/build.gradle.kts`),
which uploads to the Central Portal. `release.yml` runs `:rules:publishToMavenCentral`, which
uploads a **deployment** you then release from the Portal UI — switch to
`publishAndReleaseToMavenCentral` once you're comfortable auto-releasing.

## Cutting a release

1. Ensure `main` is green and `CHANGELOG.md` has the changes under **Unreleased**.
2. Move the Unreleased entries under a new `## [x.y.z] - YYYY-MM-DD` heading; commit on a PR.
3. Bump `version` in `rules/build.gradle.kts` so it matches the tag; merge.
4. Tag and push:
   ```bash
   git checkout main && git pull
   git tag v0.2.0 && git push origin v0.2.0
   ```
5. Watch the **Release** workflow. It will:
   - run `:rules:test`,
   - build the jar + sources + javadoc,
   - publish to Maven Central (if secrets are set),
   - create the GitHub Release with generated notes and the jar attached.
6. Release the deployment from the Central Portal, verify the artifact appears on Maven Central
   (sync can take a few minutes), and announce.

## Conformance layer (separate repo)

The EN 301 549 / EAA report + Accessibility Statement + `.xlsx` generator now lives in its own
repository at **https://github.com/Pardip235/composea11ylint-conformance** (published as
`io.github.pardip235:composea11ylint-conformance`) and releases **independently** of this engine. It
consumes this engine's `composeA11yJson` findings via the `schemaVersion` contract described above.

## Local dry run

```bash
./gradlew :rules:test
./gradlew :rules:publishToMavenLocal          # engine → ~/.m2
```

## Rollback

Artifacts on Maven Central are immutable — you cannot delete a published version. If a release is
broken, publish a new patch (`x.y.z+1`) with the fix. Delete the GitHub Release/tag only if the
publish did not reach Central.
