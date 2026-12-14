# 👋🧩 Alex Morphe patches

Morphe patch bundle for Android apps I use, built with
[Morphe Patcher](https://github.com/MorpheApp/morphe-patcher) and the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).

## ❓ About

Two apps, nine patches:

- **Asana Rebel** (`com.asanayoga.asanarebel`) — unlock Pro, skip the sign up funnel, skip the
  privacy consent screen.
- **Wim Hof Method** (`nl.deckeron.apps.innerfire`) — remove the PairIP license check, disable
  Sentry / Firebase / Facebook tracking, skip onboarding, dev-only debuggable build.

The Wim Hof Method bundle also needs a native patch of `libapp.so` (access check and post-login
route) that Morphe cannot express: see `tools/whm-build.sh` and `docs/wim-hof-method.md`.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager:
https://github.com/alexandreL/morphe-patches

<a href="https://morphe.software/add-source?github=alexandreL/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Pre-releases built from `dev` are available by enabling pre-releases in Morphe Manager.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/alexandreL/morphe-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**9 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Asana Rebel**](PATCHES.md#asana-rebel-comasanayogaasanarebel) | 3 | `6.29.0.7409` | [`com.asanayoga.asanarebel`](https://play.google.com/store/apps/details?id=com.asanayoga.asanarebel) |
| 2 | [**Wim Hof Method**](PATCHES.md#wim-hof-method-nldeckeronappsinnerfire) | 6 | `80.1.37` | [`nl.deckeron.apps.innerfire`](https://play.google.com/store/apps/details?id=nl.deckeron.apps.innerfire) |
<!-- PATCHES_END -->

## 🧑‍💻 Dev usage

- **Make all changes to the `dev` branch.**
- Build locally with `./gradlew buildAndroid` → `patches/build/libs/patches-*.mpp`, then apply it
  with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).
- Use [semantic commit](https://kapeli.com/cheat_sheets/Semantic_Commits.docset/Contents/Resources/Documents/index)
  messages: `feat:`, `fix:` (both create a pre-release on `dev`) or `chore:` (no release).
- A stable release is a merge of `dev` into `main` (no squash); `release.yml` publishes it.
  Never upload a release or edit a generated file by hand.

### 🛠️ Building locally

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # JDK 21
./gradlew buildAndroid                             # patches + Android API check
java -jar .tools/morphe-desktop.jar list-patches \
  --patches=patches/build/libs/patches-*.mpp
```

`buildAndroid` also runs `checkAndroidApi`, which fails the build when the patches file uses a JDK
API that does not exist on Android. No GitHub token is needed: the plugin comes from the Gradle
Plugin Portal and the patcher from Maven Central.

## 📜 License

Alex Patches are licensed under the [GNU General Public License v3.0](LICENSE).
