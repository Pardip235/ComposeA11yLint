# Release strategy & procedure

ComposeA11yLint is distributed as a **detekt ruleset** on **Maven Central** (so consumers can add
`detektPlugins("io.github.pardip235:composea11ylint:<version>")`) with a matching **GitHub Release**
that attaches the built jar.

## Versioning

- **Semantic Versioning** (`MAJOR.MINOR.PATCH`).
  - `PATCH` — rule false-positive fixes, docs, internal changes.
  - `MINOR` — new rules, new report output, additive Findings-JSON fields.
  - `MAJOR` — a breaking change to the Findings JSON schema (also bump `schemaVersion`) or removing/
    renaming a rule id.
- Pre-1.0 (`0.x`) means the API/schema may still move; treat `MINOR` as potentially breaking until 1.0.
- The version lives in `rules/build.gradle.kts` (`version = "..."`).

## Branch & tag strategy

- `main` is always releasable; all work lands via PRs that pass CI.
- A release is cut by tagging a commit on `main`: `vMAJOR.MINOR.PATCH` (e.g. `v0.1.0`).
- Pushing the tag triggers `.github/workflows/release.yml`, which tests, builds, publishes to Maven
  Central (if secrets are present), and creates the GitHub Release.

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

Publishing is handled by the `com.vanniktech.maven.publish` plugin in `rules/build.gradle.kts`,
which uploads to the Central Portal. `release.yml` runs `:rules:publishToMavenCentral`, which
uploads a **deployment** you then release from the Portal UI — switch to
`publishAndReleaseToMavenCentral` once you're comfortable auto-releasing.

## Cutting a release

1. Ensure `main` is green and `CHANGELOG.md` has the changes under **Unreleased**.
2. Move the Unreleased entries under a new `## [x.y.z] - YYYY-MM-DD` heading; commit on a PR.
3. Bump `version` in `rules/build.gradle.kts` if not already; merge.
4. Tag and push:
   ```bash
   git checkout main && git pull
   git tag v0.1.0
   git push origin v0.1.0
   ```
5. Watch the **Release** workflow. It will:
   - run `:rules:test`,
   - build the jar + sources + javadoc,
   - publish to Maven Central (if secrets are set),
   - create the GitHub Release with generated notes and the jar attached.
6. Verify the artifact appears on Maven Central (can take a few minutes to sync) and announce.

## Local dry run

```bash
./gradlew :rules:test
./gradlew :rules:publishToMavenLocal   # writes to ~/.m2 so you can consume it locally
```

## Rollback

Artifacts on Maven Central are immutable — you cannot delete a published version. If a release is
broken, publish a new patch (`x.y.z+1`) with the fix. Delete the GitHub Release/tag only if the
publish did not reach Central.
