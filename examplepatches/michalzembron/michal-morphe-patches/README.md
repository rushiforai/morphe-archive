# Michal Patches

Patches for use with [Morphe](https://github.com/MorpheApp/morphe-manager).

## ❓ About

Google News opens articles in your own browser (for example Brave) through Custom Tabs instead
of its in-app WebView, so the browser's ad blocking and extensions apply. Sign-in works through
MicroG (GmsCore), and the patched app installs next to the stock Google News.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/michalzembron/michal-morphe-patches

<a href="https://morphe.software/add-source?github=michalzembron/michal-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Requirements:

- [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE/releases/latest) 8.0 or newer installed, for Google sign-in.
- A browser with Custom Tabs support set as the default browser. Without one, articles open in the app as before.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.2](https://github.com/michalzembron/michal-morphe-patches/releases/tag/v1.0.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Google News**](PATCHES.md#google-news-comgoogleandroidappsmagazines) | 3 | `5.172.0.1046319940`, `5.172.0.1036439826`, `5.171.0.1009119516`, `5.170.0.999208975` | [`com.google.android.apps.magazines`](https://play.google.com/store/apps/details?id=com.google.android.apps.magazines) |
<!-- PATCHES_END -->

## 🧑‍💻 Development

Based on [morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template).

- Build locally with `./gradlew buildAndroid`. The patches file is `patches/build/libs/patches-*.mpp`.
- Check the patches against app versions with `./gradlew verifyPatches -Papks="a.apk;b.apk"`. It applies every patch to each APK
  and fails if one fails. Add a version to the compatible versions only after it passes and works on a device.
- Use [semantic commit](https://kapeli.com/cheat_sheets/Semantic_Commits.docset/Contents/Resources/Documents/index) messages:
  `feat:` and `fix:` create a release, `chore:` does not. Commits to `dev` create pre-releases, commits to `main` create releases.
- Do not create releases or edit `patches-list.json`, `patches-bundle.json`, `PATCHES.md` or `CHANGELOG.md` by hand; `release.yml` does that.

## 📜 License

Michal Patches are licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) for third-party work.
