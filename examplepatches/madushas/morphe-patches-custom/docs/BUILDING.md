# Building and releasing

## Toolchain

The bundle follows the current Morphe patch template: Gradle wrapper 9.8.1, patches plugin
`software.morphe.patches` 2.3.0, `morphe-patcher` 2.9.0, and smali `a68ae1212f`
(`gradle/libs.versions.toml`). Morphe Manager **2.11.0 or newer** is required because it
bundles patcher 2.9.0. Keep the smali pin matched to the patcher's dexlib2 graph; a newer
patcher pin than the target stable Manager's bundled version trips the Manager's
Patcher-Version gate and the bundle is refused at load even when it builds.

Do not upgrade the patcher independently without running the full test/check gate, the
extension tests, the synthetic apply job and a bundle verification pass.

## Correct build order

1. Run tests and Android API checks: `./gradlew :patches:test :patches:check
   :extensions:extension:testDebugUnitTest --no-daemon --rerun-tasks`.
2. Generate `patches-list.json`, the README index, and `PATCHES.md`.
3. Run `:patches:buildAndroid` **last**.
4. Verify the final `.mpp` with `./gradlew :patches:verifyBundle` and inspect its entries:
   patcher 2.9 bundles carry `META-INF/morphe/patch-classes` plus JVM patch `.class`
   entries, extension `.mpe` payloads and — for the current plugin/Hush/Pdb template —
   root `classes.dex`. The verifier checks patches, payloads, catalogue and SHA-256.
5. Run `scripts/verify-app` / `scripts/ci-synthetic-apply` for headless apply checks
   when an APK fixture is available; device verification should also run
   `adb shell cmd package compile -m verify -f <package>` and read logcat.
6. When releasing, download the GitHub asset and repeat the payload and metadata checks
   on those bytes.

`generatePatchesList` depends on `build`, which can replace the payload-bearing bundle
with a plain JAR. Running it after `buildAndroid` can make Manager report zero patches.
Keep `buildAndroid` as the final Gradle task and re-inspect the archive after every task.

## Release metadata

Manager reads `patches-bundle.json` from the default branch. Its `version` and tag-exact
`download_url` must identify an existing release asset, and its `description` contains the
current-release notes Manager renders as changelog cards. Write the dated
`## [version](compare) (date)` section in `CHANGELOG.md` first, using `### ` headings and
one-line `* **Scope:** text` bullets scoped to an app name (`**Runna:**`,
`**Pdb - Show profile IDs:**`), `**Shared:**` or `**Tooling:**`. Copy that exact section
into `description`; `scripts/release_notes.py --check` validates the section, bullet
scopes and metadata, and `--extract` writes the release notes file. `created_at` changes
on each release.

`CHANGELOG.md` is also required: Manager parses its dated section and scoped bullets to
show per-app changes and update badges. Manager reads a scoped bullet one line at a time,
so never wrap a bullet onto a second line; keep commit links and images out of the notes
because Manager strips them. Conventional commit prefixes (`feat(Pdb):`, `fix(Strava):`)
still describe history, but the release changelog is curated rather than generated from
git log.

## Secrets and options

Patch inputs are Morphe options or app resources, not environment variables. Do not commit
API keys, signing keys, tokens or fixtures; `scripts/check_public_hygiene.py` rejects
Google API key literals (`AIza...`). Key-like options validate strict format, default off,
fail closed on malformed host XML, and never echo supplied values in diagnostics.
