# 🧩 GodUsopp Patches

Community Android app patches by [BakaUsopp](https://github.com/BakaUsopp), built for [Morphe](https://morphe.software/).

[![License: GPLv3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Release](https://img.shields.io/github/v/release/BakaUsopp/GodUsopp?label=Release)](https://github.com/BakaUsopp/GodUsopp/releases/latest)
[![Morphe Patches](https://img.shields.io/badge/Morphe-Compatible-00AFAE.svg)](https://morphe-patches.software/)

---

## ✨ About

**GodUsopp Patches** is a modular Morphe patch bundle designed to house clean, maintainable patches across multiple Android applications. New app targets and patches will be added over time under the same unified bundle.

---

## 📲 Installation

### Morphe Manager (Recommended)

Tap the button below to add this repository directly to Morphe Manager:

<a href="https://morphe.software/add-source?github=BakaUsopp/GodUsopp">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or add the repository URL manually in **Morphe Manager → Settings → Patch Sources**:

```text
https://github.com/BakaUsopp/GodUsopp
```

Once published to the community directory, it can also be discovered on [Morphe Community Patches](https://morphe-patches.software/).

### Morphe Desktop / CLI

Download the latest `patches-*.mpp` bundle from [GitHub Releases](https://github.com/BakaUsopp/GodUsopp/releases/latest) and load it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) alongside a clean APK/APKM of the supported app version.

---

## 🩹 Patches

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/BakaUsopp/GodUsopp/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**5 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 1 | `9.96.0 build 14 74904` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 2 | <img src="https://publicmetadata.co.uk/co.nick.uzlji" width="24" height="24" align="absmiddle" alt=""> [**WebSankul Live**](PATCHES.md#websankul-live-conickuzlji) | 4 | `3.7.10` | [`co.nick.uzlji`](https://play.google.com/store/apps/details?id=co.nick.uzlji) |
<!-- PATCHES_END -->

---

## 🛠️ Building Locally

Requires **JDK 21** (or 17+) and the Android SDK (`sdk.dir` set in `local.properties` or `ANDROID_HOME`).

```bash
# Run unit tests, Android lint, and Android API compatibility check
./gradlew check

# Build the release .mpp bundle (output in patches/build/libs/patches-*.mpp)
./gradlew :patches:buildAndroid

# Regenerate patches-list.json
./gradlew generatePatchesList
```

---

## 🧱 Adding Future Patches

The repository is organized per target app so new patches can be added cleanly without restructuring the project:

```text
├── patches/src/main/kotlin/app/godusopp/patches/<app>/
│   ├── shared/Constants.kt        # App Compatibility & AppTarget definitions
│   └── <feature>/                 # Fingerprints & patch definitions
└── extensions/extension/src/main/java/app/godusopp/extension/<app>/
    └── <feature>/                 # Runtime Java/Android hooks bundled into extension.mpe
```

### Release Workflow

Releases are automated via `.github/workflows/release.yml` using Conventional Commits:

| Prefix | Effect |
|---|---|
| `feat:` | Minor release / new patch or capability |
| `fix:` | Patch release / bug fix |
| `bump:` | Patch release / updated app version target |
| `chore:` | Maintenance commit (no release published) |

Work pushed to `dev` publishes pre-releases; merging `dev` into `main` publishes a stable release, updates `patches-list.json`, `patches-bundle.json`, `PATCHES.md`, `CHANGELOG.md`, and uploads the compiled `.mpp` artifact.

---

## 📜 License & Notice

**GodUsopp Patches** is licensed under the [GNU General Public License v3.0](LICENSE).

This project is an independent third-party patch bundle compatible with Morphe and is not affiliated with or endorsed by the Morphe project or any target application vendor. See [NOTICE](NOTICE) for trademark and naming guidelines.
