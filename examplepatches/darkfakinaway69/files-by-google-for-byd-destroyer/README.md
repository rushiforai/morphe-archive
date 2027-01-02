# Files by Google for BYD Destroyer

[Morphe](https://morphe.software) patches for Files by Google on BYD head units without Google services.

Only tested on a BYD Destroyer 05 (DiLink 3.0, Android 10). I'd like to support other cars too: if you try it on yours, [open an issue](https://github.com/darkfakinaway69/files-by-google-for-byd-destroyer/issues/new) and tell me how it went.

[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/darkfakinaway69)

## Patches

| Patch | What it does |
|---|---|
| MicroG-RE support | Runs without Google Play services. |
| USB drives | Shows USB drives on Android 10. |
| Install apps | Fixes installing APKs from Files. |
| Two panes | Folders beside the home screen. |
| Display size | Larger or smaller text and buttons. |
| Disable Recents | Removes the Recents row. |
| Disable Quick Share | Removes Quick Share. |
| Disable Safe folder | Removes Safe folder. Move your files out of it first. |
| Patch log | For the developer. Leave it off unless asked. |

## Install

1. Install [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE/releases) **8.0 or newer** and open it once. On BYD, untick Morphe MicroG under **Disable Autostart**. Do this again after every MicroG update.
2. Download the version below from [APKMirror](https://www.apkmirror.com/apk/google-inc/files-go/files-by-google-1-13458-1032388827-0-release-release/files-by-google-1-13458-1032388827-0-release-5-android-apk-download/).
3. In Morphe Manager, add this patch source: `https://github.com/darkfakinaway69/files-by-google-for-byd-destroyer`
4. Patch it with **MicroG-RE support**, **USB drives** and **Install apps**, plus any others you want.
5. Install it. If Android refuses, uninstall the original Files first.

Settings are in Files: **Settings → BYD Settings**.

## App version

| App | Package | Version | Android |
|---|---|---|---|
| Files by Google | `com.google.android.apps.nbu.files` | **1.13458.1032388827.0-release** (arm64-v8a, nodpi) | 10 or newer |

Only this version works.

## Credits

GPLv3: see [LICENSE](LICENSE) and [NOTICE](NOTICE). Not affiliated with Morphe, Google or BYD. More apps and patches: [darkfakinaway69](https://github.com/darkfakinaway69).
