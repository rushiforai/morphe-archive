# 👋🧩 Ch4s3r Morphe Patches

Personal Morphe patches.

## ❓ About

Personal patches for apps I use.

| App | Patch | What it does |
|-----|-------|--------------|
| getcards (`io.cards.getcards`) | Authenticator code prompt | Asks for the authenticator app (TOTP) code when logging in. The stock app has no code field and rejects accounts with authenticator 2FA as "wrong email or password". |

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Ch4s3r/morphe-patches

<a href="https://morphe.software/add-source?github=Ch4s3r/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.1](https://github.com/Ch4s3r/morphe-patches/releases/tag/v1.0.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**getcards**](PATCHES.md#getcards-iocardsgetcards) | 1 | `6.3.1` | [`io.cards.getcards`](https://play.google.com/store/apps/details?id=io.cards.getcards) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Enter the dev environment with `devenv shell` (JDK 21 and Android SDK 36). The Morphe Gradle plugin comes from GitHub Packages, so set `GITHUB_ACTOR` and a `GITHUB_TOKEN` with `read:packages`.
- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Ch4s3r Patches are licensed under the [GNU General Public License v3.0](LICENSE)
