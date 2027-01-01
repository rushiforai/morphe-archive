# Contributing to toidicakhia's patches

Thanks for your interest in improving this patch bundle! This guide covers the local
setup, build commands, project layout, and the workflow used for changes.

For an overview of the project and the list of supported apps, see the [README](../README.md).

## Prerequisites

- JDK 21.
- Android SDK 36 (`ANDROID_HOME` or `sdk.dir` in `local.properties`).
- GitHub credentials with `read:packages` for the Morphe GitHub Packages registry.
  Set `GITHUB_ACTOR` / `GITHUB_TOKEN`, or add `gpr.user` / `gpr.key` to
  `~/.gradle/gradle.properties`.

```bash
export GITHUB_ACTOR=<your GitHub user>
export GITHUB_TOKEN=<token with read:packages>
```

## Building the patch bundle

```bash
./gradlew :patches:buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp`. Apply it with
Morphe Desktop, or with the Morphe CLI:

```bash
java -jar morphe-desktop.jar patch \
  -p patches/build/libs/patches-<version>.mpp \
  -e "Patch name" \
  app.apk
```

## Regenerating generated files

`patches-list.json`, `patches-bundle.json`, `docs/PATCHES.md`, and `CHANGELOG.md` are generated.
Do not edit them by hand. To refresh the patch metadata and details locally:

```bash
./gradlew :patches:generatePatchesList
python3 .github/scripts/generate_patches_md.py \
  toidicakhia/morphe-app-patches main patches-list.json docs/PATCHES.md
```

The script rewrites all of `docs/PATCHES.md`, including the per-app anchors used by the
app table in `README.md`. Keep those anchors stable when changing the generator.

## Continuous integration

CI is scoped to the integration branch:

- Pushes to `dev` and pull requests targeting `dev` run the unit tests plus CodeQL
  analysis for GitHub Actions and Java/Kotlin.
- A push to `dev` that passes all CI jobs also publishes a versioned dev
  prerelease (see [Dev builds](#dev-builds)).
- `main` has no CI. It is release-only, so a merge to `main` does not run tests or
  CodeQL.
- The stable [release workflow](../.github/workflows/release.yml) is manual only; it
  runs when dispatched from the Actions tab.

Open pull requests against `dev`, not `main`.

## Releases

Releases are created manually. Run the [release workflow](../.github/workflows/release.yml)
from the Actions tab (**Run workflow**) on `main`. [`.releaserc`](../.releaserc) determines
the next version from the commit history and publishes the bundle with
[semantic-release](https://semantic-release.gitbook.io/). The patch component is
kept in `0..9`: a patch release after `1.13.9` becomes `1.14.0`, not `1.13.10`.

Do not create releases or edit generated files by hand. Do not force-push
semantic-release commits: if a release is broken, create a new release instead of
rewriting the old one.

### Dev builds

The [dev build workflow](../.github/workflows/dev-build.yml) runs automatically after a
push to `dev` passes CI, so every merged commit is published for on-device testing without
cutting a stable release. You can also run it manually from any branch (**Run workflow**).
Each build is its own prerelease tagged `v<next patch>-dev.<N>`, with `<N>` incrementing
from `.1` for that target version (for example `v1.15.8-dev.1`). The tag always sorts
above the last stable release and below the next one.

Each release carries `patches-<version>.mpp`, `patches-list.json`, and
`patches-bundle-dev.json`.

Builds from `dev` also commit the new metadata to `patches-bundle.json` on the `dev`
branch. That is the file Morphe Manager reads for a source's pre-release toggle, so add
`https://github.com/toidicakhia/morphe-app-patches` as a source and turn on
**pre-release** to be offered the latest dev build.

A manual build from any other branch leaves the `dev` branch alone and does not move the
pre-release channel. Test that build by adding its own `patches-bundle-dev.json` URL as a
separate source:

```
https://github.com/toidicakhia/morphe-app-patches/releases/download/v<version>/patches-bundle-dev.json
```

Dev builds never write `gradle.properties` or `CHANGELOG.md`, and dev releases stay
prereleases so `releases/latest` keeps pointing at the stable bundle.

## Upstream version check

The [app version check workflow](../.github/workflows/app-version-check.yml) runs every 6
hours against `dev`. The workflow file lives on `main` because scheduled workflows only
run from the default branch, but it checks out `dev` so it compares the versions declared in
`dev`'s `patches-list.json` with the latest published app versions
from Play Store, APKCube, APKMirror, and APKPure (the newest reported version wins), and
collects apps that published something newer in one issue per app labelled
`app-version-report`. Each app issue is updated on every run and closed once that app is
current again. Optionally set a `DISCORD_WEBHOOK_URL` secret to also post versions that were not
in the previous report.

APKMirror is behind Cloudflare on its HTML pages and search endpoint, so the script only queries
packages listed in `APKMIRROR_APP_PATHS` (package → APKMirror `org/slug`) through their release
feed at `https://www.apkmirror.com/apk/<org>/<slug>/feed/`, which answers plain HTTP. Packages
without a configured path skip APKMirror entirely instead of searching, since the search endpoint
is Cloudflare-challenged and would only add failed requests. When a feed is itself challenged, the
script falls back to the FlareSolverr service container at `FLARESOLVERR_URL` (default
`http://localhost:8192/v1`). All solves within a run share one browser session so the Cloudflare
cookies are solved once per run; direct fetches reuse those cookies. Cookies are never persisted
between runs, so every app version check starts by obtaining a fresh cookie instead of replaying
a saved jar. A host that fails a solve enters a job-local cooldown
(`.cache/flaresolverr_hosts.json`; override with `FLARESOLVERR_STATE_FILE` or
`FLARESOLVERR_HOST_COOLDOWN_SECONDS`, default one hour) so remaining
lookups fail fast instead of each paying the solve timeout; a successful solve clears it.
FlareSolverr `request.get` calls use a minimum 120s `maxTimeout` independent of `--timeout`
(challenge solving routinely exceeds 30s, which FlareSolverr reports as HTTP 500), retry once
after a failure — recreating the session when its browser died — and surface FlareSolverr's own
error message in the report. Likewise,
`SKIPPED_SOURCES` lists package/source pairs that never publish a version (for example Play for
G Navigation, APKCube for NCT, and Play and APKCube for T2S) so they are not checked again. A
source that cannot be reached is recorded in the report for that app and does not stop the other
sources. Definite HTTP client errors such as `404` or `403` fail immediately without a retry, so a
missing listing does not cost the retry delay.

Run the check locally without touching issues or webhooks (start FlareSolverr first if you
want APKMirror fallback results):

```bash
docker run -d --name flaresolverr -p 8192:8191 ghcr.io/flaresolverr/flaresolverr:latest
python3 .github/scripts/check_app_versions.py --dry-run --json-out /tmp/app-version-report.json
```

Add `--packages com.locket.Locket` to check a single package, or `--jobs 4` to change how
many apps are checked concurrently. The check only reports; supporting a newer version still
needs the usual fingerprint work described under Tips.

## Project layout

- `patches/src/main/kotlin/me/toidicakhia/patches/` — patch code, grouped by app.
  Apps with many patches may split them into category subpackages, such as
  `locket/camera/`, `locket/gold/`, and `locket/privacy/`.
- `patches/src/main/kotlin/me/toidicakhia/patches/util/` — generic helpers shared by
  patches, such as byte-array, Hermes-pattern and manifest utilities.
- `patches/src/main/kotlin/me/toidicakhia/patches/shared/` — compatibility declarations
  and shared patch helpers.
- `extensions/extension/` — Java code injected into patched apps, grouped by app
  (`locket/`, `netmonster/`, `vtvgo/`) with shared UI helpers in `patchesmenu/`.
- `.github/scripts/` — helper scripts that regenerate `docs/PATCHES.md` and check
  upstream app versions (tests under `.github/scripts/tests/`).
- `.github/workflows/` — CI and release automation.
- `patches-list.json`, `patches-bundle.json`, `docs/PATCHES.md`, `CHANGELOG.md` — generated
  metadata, patch details, and release history. Do not edit them by hand.

## Development workflow

- Branch from `dev` and open pull requests against `dev`. `main` is release-only
  and has no CI.
- Use [semantic commit](https://kapeli.com/cheat_sheets/Semantic_Commits.docset/Contents/Resources/Documents/index)
  messages:
  - `feat: add a new feature`
  - `fix: fix a problem`
  - `chore: a change that should not appear in the user-facing changelog`
- Build the bundle locally with `./gradlew :patches:buildAndroid`.
- Do not edit generated files by hand.
- Write patch names in sentence case: capitalize only the first word, acronyms, and
  proper names (for example `Bypass SSL pinning`, `Unlock Locket Gold`).

## Tips

- See the [patcher documentation](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/1_patcher_intro.md)
  for examples of patches and fingerprints.
- When adding support for a new app version, verify every fingerprint against the exact
  APK and update the compatibility target in `shared/Constants.kt`.
- When adding or removing a supported app, update the app dropdowns in
  `.github/ISSUE_TEMPLATE/bug_report.yml`, `feature_request.yml`, and
  `suggest_app_update.yml` so they match the supported-apps table in `README.md`.

## License

By contributing, you agree that your contributions are licensed under the
[GNU General Public License v3.0](../LICENSE).
