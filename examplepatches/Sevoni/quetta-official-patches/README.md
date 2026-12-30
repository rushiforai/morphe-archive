# Quetta Browser Patches

A collection of [Morphe](https://morphe.software) patches for **Quetta Browser 2.2.8** (`net.quetta.browser.official`, versionCode `1560327`, `arm64-v8a`).

## About

These patches are built for the Quetta Browser 2.2.8 Chromium-based Android browser. They clean up trackers and UI annoyances, restore player gestures, and add YouTube-style accumulated double-tap seek to both built-in video players:

- **Remove splash logo** — replaces the Android 12+ splash-screen Quetta logo with a transparent image.
- **Remove trackers and analytics** — disables Quetta analytics and crash reporting (Mixpanel, Firebase, Sentry, Crashlytics, Chromium UMA), sets the Firebase collection opt-out flags and removes the Firebase Messaging / GMS measurement manifest components.
- **Remove debug info** — disables remote DevTools, the in-app DevTools screen, the hidden developer screen and removes the custom debug permission.
- **Remove rate us popup** — disables the automatic "Enjoy Quetta?" 5-star popup; the manual "Rate Us" item in settings remains.
- **Remove default browser promo from menu** — hides the "Set Quetta As Default Browser" banner in the 3-dot bottom-sheet menu and the "Make Quetta default" row in the Chromium app menu; the Settings row remains.
- **Disable player brightness/volume swipes** — vertical swipes no longer change screen brightness or media volume in either player; horizontal seeking and double-tap seeking remain.
- **Accumulate double-tap seek** — repeated double-taps accumulate 10 s, 20 s, 30 s... and reset after a 1 second pause, shown in a translucent pill on the tapped side.
- **Clone app** — renames the package to `net.quetta.browser.clone` (configurable through the `packageName` option) so the patched build installs alongside the official app with its own profile. Enabled by default.

All patches target the official `net.quetta.browser.official` 2.2.8 build. Use Morphe Manager or Morphe Desktop to apply them to the original APK; no prebuilt patched APK is distributed here.

## How to use these patches

Click the button below, or manually add this repo URL to Morphe Manager: https://github.com/Sevoni/quetta-official-patches

<a href="https://morphe.software/add-source?github=Sevoni/quetta-official-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches list

<!-- PATCHES_START -->
> **[v1.0.1](https://github.com/Sevoni/quetta-official-patches/releases/tag/v1.0.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**8 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Quetta Browser**](PATCHES.md#quetta-browser-netquettabrowserofficial) | 8 | `2.2.8` | [`net.quetta.browser.official`](https://www.quetta.net/products/android) |
<!-- PATCHES_END -->

## Building locally

Requirements: JDK 17+ (JDK 21 recommended), Android SDK (`ANDROID_HOME` or `ANDROID_SDK_ROOT`), and a Morphe patcher compatible with the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).

```bash
# Linux / macOS: run generatePatchesList before buildAndroid (order matters)
./gradlew :patches:generatePatchesList :patches:buildAndroid

# Windows
gradlew.bat :patches:generatePatchesList :patches:buildAndroid
```

The built bundle is written to `patches/build/libs/patches-<version>.mpp`. Apply it to the original Quetta Browser 2.2.8 APK with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager.

Regenerate the metadata locally after a release or when checking the repo:

```bash
./gradlew :patches:generatePatchesList
python3 .github/scripts/generate_patches_readme.py <owner/repo> <branch> patches-list.json README.md PATCHES.md
```

## Releases and signing

Releases are created automatically by [semantic-release](https://semantic-release.gitbook.io/) in [`.github/workflows/release.yml`](.github/workflows/release.yml):

- Pushes to `main` create stable releases; pushes to `dev` create pre-releases.
- Commit messages follow Conventional Commits: `feat:`, `fix:`, `perf:`, `bump:` and `chore:`.
- `patches-list.json`, `patches-bundle.json`, `README.md`, `PATCHES.md` and `CHANGELOG.md` are generated/updated by the release workflow. Do not edit them by hand.
- Release `.mpp` files are signed when the repository secret `MORPHE_SIGNING_KEY` is configured. The matching public key is committed as `morphe-signing.pub`; keep `morphe-signing.key` private and never commit it.

See [RELEASE.md](RELEASE.md) for the first-release checklist (GitHub Actions permissions, secrets, Morphe website submission).

## Credits

- Built on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
- Quetta Browser is a trademark of its respective owner; these patches are unofficial and not affiliated with Quetta or the Morphe project.

## License

Licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE).
