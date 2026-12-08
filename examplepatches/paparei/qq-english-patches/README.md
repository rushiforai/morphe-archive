# QQ English Patches

[Add to Morphe Manager](https://morphe.software/add-source?github=paparei/qq-english-patches), choose your stock QQ **9.3.95** APK (version code **17218**), and enable **English UI**. The bundle does not contain QQ. It replaces plain default string resources; hardcoded text and web pages can remain Chinese. Back up local chats before replacing an existing install: Morphe signs the patched APK with a different key.

**Slim QQ** supports **9.3.75** and **9.3.95**. On 9.3.95, select it alone or alongside **English UI**. Deselect Slim QQ if you only want translations.

For chat messages, install the Google Translate Android app and enable **Google Translate**. Long-press a text message or select a phrase and tap **Google Translate**. Only that text opens in the Google app, not inline in QQ. No extra QQ confirmation, Samsung language pack, API key, or billing is required.

## ❓ About

The patch comes from diffing the original APK against the lite APK:

| Part | Result |
|---|---|
| `classes*.dex` | identical, so there are **no bytecode changes** |
| `resources.arsc`, `res/` | identical |
| assets + native libraries | **113 entries removed** (~88 MB) |
| `AndroidManifest.xml` | **41 `<application>` children removed** |

### How to use these patches

Add this repo to Morphe Manager: https://github.com/paparei/qq-english-patches

<a href="https://morphe.software/add-source?github=paparei/qq-english-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.6.1](https://github.com/paparei/qq-english-patches/releases/tag/v1.6.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;3 patches total
<details open>
<summary>📦 QQ&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**Package name:** `com.tencent.mobileqq`

**🎯 Supported versions:**

| 9.3.95 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [English UI](#english-ui) | Replaces QQ's Chinese UI strings with English translations. |  |
| [Google Translate](#google-translate) | Adds Google Translate alongside QQ's Translate action in the text message menu. |  |
| [Slim QQ](#slim-qq) | Reproduces the QQ Lite build: removes game center / mini games, Super QQ Show (ZPlan, UE4, Filament), crash/monitoring native libraries and other bundled extras, together with their AndroidManifest components. | • Remove game center<br>• Remove Super QQ Show<br>• Remove telemetry libraries<br>• Remove miscellaneous extras |

</details>

<!-- PATCHES_END -->

### 🛠️ Building locally

- Add a GitHub PAT with `read:packages` to `~/.gradle/gradle.properties` (`gpr.user` / `gpr.key`).
- Run `./gradlew buildAndroid`
- The built patches .mpp file is in `patches/build/libs/patches-*.mpp`
- Patch with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop):
  `java -jar morphe-desktop-all.jar patch --patches patches-*.mpp QQ_9.3.75.apk`

## ⚠️ Notes

- Removed features (games, Super QQ Show and so on) will fail or show errors when opened. That is expected.
- The telemetry native libraries are loaded by Java code that stays in the APK. The lite reference build
  ships without them as well, but if a specific device crashes at startup, re-patch with `removeTelemetry=false`.

## 📜 License

Licensed under the [GNU General Public License v3.0](LICENSE)
