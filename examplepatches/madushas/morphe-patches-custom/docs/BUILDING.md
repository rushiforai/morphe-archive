# Building and releasing

## Toolchain

The bundle follows the official Morphe patch template: Gradle 9.9.3, patches plugin 2.1.2, patcher 2.8.1, and smali `5a5249e22f`. Morphe Manager **2.10.1 or newer** is required because it bundles patcher 2.8.1.

Do not upgrade the patcher past the stable Manager's bundled version. Recheck the official template and Manager release before changing these pins.

## Correct build order

1. Run tests and Android API checks.
2. Generate `patches-list.json`, the README index, and `PATCHES.md`.
3. Run `:patches:buildAndroid` **last**.
4. Verify `classes.dex` and expected extension classes in the final `.mpp`.
5. When releasing, download the GitHub asset and repeat the DEX and metadata checks on those bytes.

`generatePatchesList` depends on `build`, which can replace the DEX-bearing bundle with a plain JAR. Running it after `buildAndroid` can make Manager report zero patches.

## Release metadata

Manager reads `patches-bundle.json` from the default branch. Its `version` and tag-exact `download_url` must identify an existing release asset, and its `description` contains the generated current-release notes. `created_at` changes on each release.

`CHANGELOG.md` is also required: Manager parses its scoped bullets to show per-app changes and update badges. Use `feat`, `fix`, `perf`, and `bump` with app scopes such as `fix(Pdb - Soul history): …` or `bump(Strava): …`.
