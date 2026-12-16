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

## Releases

Releases are created manually. Run the [release workflow](../.github/workflows/release.yml)
from the Actions tab (**Run workflow**) on `main`. [`.releaserc`](../.releaserc) determines
the next version from the commit history and publishes the bundle with
[semantic-release](https://semantic-release.gitbook.io/). The patch component is
kept in `0..9`: a patch release after `1.13.9` becomes `1.14.0`, not `1.13.10`.

Do not create releases or edit generated files by hand. Do not force-push
semantic-release commits: if a release is broken, create a new release instead of
rewriting the old one.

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
- `.github/scripts/` — helper script that regenerates `docs/PATCHES.md`.
- `.github/workflows/` — CI and release automation.
- `patches-list.json`, `patches-bundle.json`, `docs/PATCHES.md`, `CHANGELOG.md` — generated
  metadata, patch details, and release history. Do not edit them by hand.

## Development workflow

- Make changes on the `main` branch.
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
