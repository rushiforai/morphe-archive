# Bliola Patches

## Building

- Always build the patches file with `./gradlew buildAndroid`, and run it last: `checkApk` and `check` can overwrite `patches/build/libs/patches-*.mpp` with one that lacks the Android code.

## Adding patches

- Group switchable features by domain into a shared `phoenixFeaturePatch` (e.g., `Hide promotions`, `Hide chat components`), with `default = true` on the patch and per-switch defaults on each `SwitchedFeature`.
- Create a standalone patch only when a feature needs a patch-time choice: distinct privacy or ABI tradeoffs (e.g., `Translate messages`), no runtime switch, or an opt-in experimental feature (`default = false` on the patch, `default = true` on its switch).
- Keep existing `SharedPreferences` switch keys (the extension method name after `->`) stable so users keep their saved settings across updates.
- Run `./gradlew :patches:checkApk` on any change to a patch or to the name or parameters of an extension function that patches call. It fails when the extension lacks what patched code uses, which CI can't check without a Discord APKM.

## Upgrading Discord

- Put the new version's APKM in `local/` and run `./gradlew :patches:checkApk` until every patch applies. The bridge patch also fails when Discord's bridge lacks a name that phoenix-runtime uses.
- Keep the previous version's APKM in `local/` too: `checkApk` then lists the extension's view ids and Phoenix icons that Discord no longer has. They don't fail it, so look each one up and remove or replace it.
- Once it passes, test the patched app signed in on a device before you release.

## Releases and PRs

- Target `dev` for feature and fix PRs; `main` is updated via the automated `dev` → `main` PR.
- Use `feat(Discord):` or `fix(Discord):` commits for user-visible changes so semantic-release publishes a release and regenerates `patches-list.json`, `PATCHES.md`, and `README.md` (leave those generated files untouched in PRs).
