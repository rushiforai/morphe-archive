# 🧩 CursedXenxz Patches

Morphe patches for apps I like.

## ❓ About

Currently includes patches for **CricFy TV** (v7.5):

- **Remove ads** — disables the Unity Ads SDK so no ads load or show.
- **Unlock premium** — rewarded-ad unlocks are granted instantly, without watching an ad.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/CursedXenxz/cricfy-patches

<a href="https://morphe.software/add-source?github=CursedXenxz/cricfy-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/CursedXenxz/cricfy-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**CricFy TV**](PATCHES.md#cricfy-tv-comcricfytvsports) | 2 | `7.5` | [`com.cricfytv.sports`](https://play.google.com/store/apps/details?id=com.cricfytv.sports) |
<!-- PATCHES_END -->

## 🧑‍💻 Dev usage

- **Make all changes to the `dev` branch.**
- For local development work build your patches using the gradle task `./gradlew buildAndroid` to generate the mpp file found in `patches/build/libs/patches-*.mpp`. Apply your patches locally using Morphe Desktop tool like any other patch bundle.
- Always use [Semantic commit](https://kapeli.com/cheat_sheets/Semantic_Commits.docset/Contents/Resources/Documents/index) messages for commits. To keep it simple use only 3 commit message types:
  - `feat: Added a new feature`
  - `fix: Some problem now fixed`
  - `chore: Random change you do not want in the user facing changelog`
- Commits of `fix:` and `feat:` will automatically generate new pre-releases and `chore:` will not create a new release.
- Users can apply your dev branch releases by enabling `pre-release` in Morphe Manager patch sources.
- When your dev branch is ready, and you want a stable release, merge dev branch to main (do not squash, and only merge).
- **Always use semantic release (release.yml)**. Do not manually upload or create releases by hand
  because many files must be updated and release.yml handles everything.

## 📄 License

GPLv3 — see [LICENSE](LICENSE).
