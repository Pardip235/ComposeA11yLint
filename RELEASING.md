# Release strategy & procedure

ComposeA11yLint ships **two independent artifacts** on **Maven Central**, each with a matching
**GitHub Release** that attaches the built jar:

| Module | Coordinates | What it is |
|---|---|---|
| `:rules` | `io.github.pardip235:composea11ylint` | The detekt ruleset (the engine). |
| `:conformance` | `io.github.pardip235:composea11ylint-conformance` | EN 301 549 / EAA report + Accessibility Statement + `.xlsx` generator. |

Both live under the same verified namespace `io.github.pardip235`, so there is **no extra namespace
setup** for the second artifact.

## Why they release independently

`:conformance` does **not** depend on the `:rules` jar — it only *reads* the Findings JSON the engine
emits (its own deps are just gson + poi). So the two modules are decoupled and version on their own
cadence: a rule false-positive fix ships as a `:rules` patch without touching `:conformance`, and a
new clause-map entry ships as a `:conformance` release without re-releasing the engine.

The **only** coupling is a data contract — the Findings JSON `schemaVersion` (see below).

## Versioning

- **Semantic Versioning** (`MAJOR.MINOR.PATCH`), tracked **per module**.
- Version lives in each module's own build file: `rules/build.gradle.kts` and
  `conformance/build.gradle.kts`.
- `:rules`
  - `PATCH` — rule false-positive fixes, docs, internal changes.
  - `MINOR` — new rules, new report output, **additive** Findings-JSON fields.
  - `MAJOR` — a breaking Findings JSON change (also bump `schemaVersion`) or removing/renaming a rule id.
- `:conformance`
  - `PATCH` — clause-map corrections, doc wording, generator fixes.
  - `MINOR` — new criteria, new output (e.g. added sheet/section), new rule attributions.
  - `MAJOR` — dropping support for an older Findings `schemaVersion`, or a breaking output change.
- Pre-1.0 (`0.x`): treat `MINOR` as potentially breaking until 1.0.

### Findings schemaVersion — the compatibility contract

The engine emits `findings.json` with a `schemaVersion` (currently **1**). `:conformance` declares the
schema it understands via `SUPPORTED_SCHEMA` in `Main.kt`.

- **Additive** engine fields → engine `MINOR`, same `schemaVersion`; no conformance change needed.
- **Breaking** engine schema change → engine `MAJOR` **and** bump `schemaVersion`; then release a
  matching `:conformance` that raises `SUPPORTED_SCHEMA`.
- If conformance reads a `schemaVersion` newer than it supports, it prints a warning and still
  produces an honest (possibly incomplete) report — it does not crash.

Keep the `schemaVersion` table in `README.md` in sync when this changes.

## Branch & tag strategy

- `main` is always releasable; all work lands via PRs that pass CI (CI now builds **both** modules).
- A release is cut by tagging a commit on `main` with a **module-prefixed** semver tag:
  - `rules-vMAJOR.MINOR.PATCH` → releases the engine (e.g. `rules-v0.2.1`)
  - `conformance-vMAJOR.MINOR.PATCH` → releases the conformance layer (e.g. `conformance-v0.1.0`)
- Pushing the tag triggers `.github/workflows/release.yml`, which derives the module + version from
  the tag, **verifies the tag matches that module's build version**, tests, builds, publishes to
  Maven Central (if secrets are present), and creates the GitHub Release.

## One-time setup (before the first release)

1. **Central Portal account** at https://central.sonatype.com. Verify the namespace
   `io.github.pardip235` — the `io.github.<user>` namespace is verified automatically against the
   GitHub account `Pardip235`, so no DNS is required. This one namespace covers **both** artifacts.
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
   `./gradlew :rules:test` / `:conformance:test` never need any of them.

Both modules publish via the `com.vanniktech.maven.publish` plugin (in each module's build file),
which uploads to the Central Portal. `release.yml` runs `:<module>:publishToMavenCentral`, which
uploads a **deployment** you then release from the Portal UI — switch to
`publishAndReleaseToMavenCentral` once you're comfortable auto-releasing.

## Cutting a release (per module)

1. Ensure `main` is green and `CHANGELOG.md` has the changes under **Unreleased**.
2. Move the Unreleased entries under a new `## [x.y.z] - YYYY-MM-DD` heading; commit on a PR.
3. Bump `version` in the **module you're releasing** (`rules/build.gradle.kts` **or**
   `conformance/build.gradle.kts`) so it matches the tag; merge.
4. Tag with the module prefix and push:
   ```bash
   git checkout main && git pull
   # engine:
   git tag rules-v0.2.1 && git push origin rules-v0.2.1
   # conformance:
   git tag conformance-v0.1.0 && git push origin conformance-v0.1.0
   ```
5. Watch the **Release** workflow. It will:
   - resolve the module + version from the tag and **fail early if the tag ≠ the build version**,
   - run `:<module>:test`,
   - build the jar + sources + javadoc,
   - publish to Maven Central (if secrets are set),
   - create the GitHub Release with generated notes and the jar attached.
6. Release the deployment from the Central Portal, verify the artifact appears on Maven Central
   (sync can take a few minutes), and announce.

### First release — order

Ship `rules-v*` first so a real `findings.json` exists, then `conformance-v*`. After that they are
fully independent.

## Local dry run

```bash
./gradlew :rules:test :conformance:test
./gradlew :rules:publishToMavenLocal          # engine → ~/.m2
./gradlew :conformance:publishToMavenLocal    # conformance → ~/.m2
```

## Rollback

Artifacts on Maven Central are immutable — you cannot delete a published version. If a release is
broken, publish a new patch (`x.y.z+1`) with the fix on that module. Delete the GitHub Release/tag
only if the publish did not reach Central.
