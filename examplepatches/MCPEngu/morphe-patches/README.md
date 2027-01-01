# 🧩 MCPEngu Patches

Patches for apps I like, built with the [Morphe patcher](https://github.com/MorpheApp/morphe-patcher).

## ❓ How to use these patches

Add these patches to Morphe: https://morphe.software/add-source?github=MCPEngu/morphe-patches

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.0.1](https://github.com/MCPEngu/morphe-patches/releases/tag/v1.0.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**13 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Bitwarden**](PATCHES.md#bitwarden-comx8bitbitwarden) | 1 | — | [`com.x8bit.bitwarden`](https://play.google.com/store/apps/details?id=com.x8bit.bitwarden) |
| 2 | [**Samsung Browser**](PATCHES.md#samsung-browser-comsecandroidappsbrowser) | 12 | `31.0.2.63` | [`com.sec.android.app.sbrowser`](https://play.google.com/store/apps/details?id=com.sec.android.app.sbrowser) |
<!-- PATCHES_END -->

## 🧑‍💻 Dev usage

- **Make all changes to the `dev` branch.**
- For local development work build your patches using the gradle task `./gradlew buildAndroid` to generate the mpp file found in `patches/build/libs/patches-*.mpp`. Apply your patches locally using Morphe Desktop like any other patch bundle.
- Always use [semantic commit](https://kapeli.com/cheat_sheets/Semantic_Commits.docset/Contents/Resources/Documents/index) messages. To keep it simple use only 3 commit message types:
  - `feat: Added a new feature`
  - `fix: Some problem now fixed`
  - `chore: Random change you do not want in the user facing changelog`
- Commits of `fix:` and `feat:` will automatically generate new releases and `chore:` will not create a new release. Commits on `dev` generate pre-releases.
- When your `dev` branch is ready, and you want a stable release, merge `dev` to `main` (do not squash, and only merge).
- **Always use semantic release (release.yml)**. Do not manually upload or create releases by hand because many files must be updated and release.yml handles everything.

See the [patcher documentation](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/1_patcher_intro.md) for examples of creating patches and fingerprints.

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`

### 🔏 Signing releases

Releases are signed when the `MORPHE_SIGNING_KEY` repository secret is set. To create or replace the signing key:

1. Run `./gradlew generateSigningKey`. It creates `morphe-signing.pub` and `morphe-signing.key`.
2. Commit `morphe-signing.pub`. Never commit `morphe-signing.key`; it is ignored by git.
3. Add the content of `morphe-signing.key` as the `MORPHE_SIGNING_KEY` secret in the repository settings
   (Settings > Secrets and variables > Actions), then keep a backup of the key somewhere safe and delete the file.

Every release, including dev pre-releases, is signed from then on. If the key is lost or leaks, create a new one the same way; users have to confirm the new key in Morphe Manager before the next release.

## 📜 License

MCPEngu Patches are licensed under the [GNU General Public License v3.0](LICENSE)
