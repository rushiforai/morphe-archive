# Morphe Reddit Phone Link Patches

[![Target App](https://img.shields.io/badge/Reddit-com.reddit.frontpage-FF4500?style=flat-square)](https://github.com/ilko-nikolov/morphe-reddit-phonelink-patches)
[![Morphe](https://img.shields.io/badge/Morphe-Patcher%202.8.2+-0078D4?style=flat-square)](https://morphe.software)
[![Reddit versions](https://img.shields.io/badge/Reddit%20versions-any-2EA043?style=flat-square)](#included-patches-and-version-compatibility)
[![License: GPLv3](https://img.shields.io/badge/license-GPLv3-blue?style=flat-square)](LICENSE)

[Българска версия](docs/README.bg.md) | [Technical & agent guide](AGENTS.md)

Fix Reddit Android notifications getting silently dropped by Microsoft Link to Windows, so they arrive on Windows 11 Phone Link as real toast banners.

This small [Morphe](https://morphe.software) patch bundle (`.mpp`) focuses only on Reddit's broken notification flags and combines cleanly with official Morphe Patches (`2.5.0+`) in Morphe Manager Expert Mode. Pair it with [win11-phonelink-open-in-browser](https://github.com/ilko-nikolov/win11-phonelink-open-in-browser) to open Reddit notification clicks directly in your Windows default browser.

> [!NOTE]
> AI-written codebase: this project (reverse engineering, Kotlin patch code, GitHub Actions workflows, and documentation) was written by AI, built and refined with Gemini 4 Neon (Extra High), under human direction and verified on a live Android and Windows 11 setup.

## What problem this solves

Even when Reddit is enabled as "Feeds + banners" in Microsoft Phone Link, single Reddit notifications never reach Windows at all, and grouped notifications often fail to show a Windows toast banner. Two bugs cause this:

1. Unconditional `FLAG_GROUP_SUMMARY`: Reddit's Android push composer calls `setGroup(commentId)` and unconditionally sets `setGroupSummary(true)` even on a single standalone notification with no children (`originalFlags=AUTO_CANCEL|GROUP_SUMMARY`). Android's Link to Windows skips `GROUP_SUMMARY` notifications so grouped alerts are not duplicated on PC, dropping individual Reddit notifications on the phone before anything is sent to Windows.
2. Default channel importance below Windows' toast threshold: Reddit creates its main `notifications` channel with `IMPORTANCE_DEFAULT` (`3`). Windows Phone Link (`PhoneExperienceHost.dll`) requires `importance >= 4` (`IMPORTANCE_HIGH`) to show a Windows toast banner; notifications with `importance <= 3` stay inside the Phone Link feed without a banner (`reason: "NotImportant"`).

| Behavior | Stock Reddit Android | With Morphe Reddit Phone Link Patches |
| :--- | :--- | :--- |
| Single Reddit notification flags | `AUTO_CANCEL\|GROUP_SUMMARY` (dropped by Link to Windows) | `AUTO_CANCEL` (forwarded to Windows immediately) |
| Default `notifications` channel (fresh install) | `IMPORTANCE_DEFAULT` (`3`, no Windows toast banner) | `IMPORTANCE_HIGH` (`4`, Windows toast banners enabled) |
| Works alongside official Morphe Patches (`2.5.0+`) | N/A | Yes, via Morphe Manager Expert Mode |
| Future Reddit versions | N/A | Supported automatically (`AppTarget(version = null)`) |

## Quick start

### Option 1: Remote GitHub source in Morphe Manager (recommended)

1. Open Morphe Manager on Android and turn on Expert Mode in Settings (needed to combine multiple patch sources).
2. Add this repository as a patch source:
   - Tap the direct link on your phone: https://morphe.software/add-source?github=ilko-nikolov/morphe-reddit-phonelink-patches
   - Or manually add `https://github.com/ilko-nikolov/morphe-reddit-phonelink-patches` in Morphe Manager -> Patch sources.
3. Patch `com.reddit.frontpage` using your stock Reddit APK/APKM: keep your usual selections from official Morphe Patches, and make sure `Fix Phone Link notifications` (and `High-importance notifications channel`) are enabled from this source.
4. Install/update the patched APK. Morphe Manager signs with your existing keystore, so your Reddit login stays intact.

### Option 2: Local `.mpp` file

1. Download `patches-1.0.0.mpp` from [GitHub Releases](https://github.com/ilko-nikolov/morphe-reddit-phonelink-patches/releases).
2. In Morphe Manager (Expert Mode) -> Patch sources -> Add local file -> pick the downloaded `.mpp`.
3. Select its patches alongside official Morphe Patches when patching Reddit.

> [!IMPORTANT]
> Note for existing Reddit installs: Android locks a notification channel's importance the first time it is created. If Reddit was already installed before applying this bundle, open Android Settings -> Apps -> Reddit -> Notifications -> `Notifications` and turn on "Banner" / "Pop on screen" so Android raises `mImportance` to `4`.

---

## Included patches and version compatibility

<details>
<summary>Patch list and why updates keep working</summary>

| Patch name | Default | What it changes |
| :--- | :--- | :--- |
| `Fix Phone Link notifications` | Enabled | Forces `false` (`0`) into `android.app.Notification$Builder.setGroupSummary(boolean)` inside `NotificationCompatBuilder.build()`. |
| `High-importance notifications channel` | Enabled | Overrides the importance argument passed to `android.app.NotificationChannel.<init>` for the `"notifications"` channel from `3` to `4` (`IMPORTANCE_HIGH`). |

Why this bundle survives Reddit app updates:

- `Constants.kt` declares `AppTarget(version = null)` with no signature lock, so Morphe Manager accepts any version of `com.reddit.frontpage` without version warnings.
- Neither fingerprint relies on R8-obfuscated class, method, or field names. Both match stable Android framework signatures (`Landroid/app/Notification$Builder;->setGroupSummary(Z)Landroid/app/Notification$Builder;` and `"notifications"` + `Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V`).
- As long as Reddit builds notifications through `NotificationCompat.Builder` and keeps the `"notifications"` channel ID, new Reddit versions continue to patch without updating this bundle.

</details>

<details>
<summary>Building and verifying locally</summary>

Requirements: JDK 17 or JDK 21 (no Android SDK is needed because there is no Android extension module).

```powershell
# Windows
.\gradlew.bat :patches:buildAndroid --no-daemon
```

```bash
# Linux / macOS
./gradlew :patches:buildAndroid --no-daemon
```

The compiled bundle is written to `patches/build/libs/patches-1.0.0.mpp` (`Patcher-Version: 2.8.2`, compatible with Morphe Manager `2.10.2+` and `morphe-desktop`).

Optional dry-run verification against a Reddit APK with `morphe-desktop`:

```powershell
java -jar morphe-desktop-all.jar list-patches --patches patches\build\libs\patches-1.0.0.mpp -p -v -x
java -jar morphe-desktop-all.jar patch --patches patches\build\libs\patches-1.0.0.mpp --out test-patched.apk reddit-base.apk
```

</details>

## How it works under the hood

<details>
<summary>Architecture diagram and verified Dalvik bytecode changes</summary>

```mermaid
flowchart LR
    Composer["Reddit Push Composer (sets setGroupSummary(true))"] --> Builder["NotificationCompatBuilder.build()"]
    Builder -->|"Patched: const/4 vX, 0x0"| API["Notification.Builder.setGroupSummary(false)"]
    API -->|"flags=AUTO_CANCEL, importance=4"| LTW["Link to Windows (Android)"]
    LTW -->|"Forwards to PC"| PL["Windows 11 Phone Link Toast Banner"]
    PL -->|"Optional companion plugin"| Browser["Default Windows Browser"]
```

Verified on `com.reddit.frontpage` `2026.40.0`:

1. `Fix Phone Link notifications` patches the single call site of `Notification$Builder.setGroupSummary(Z)` in `NotificationCompatBuilder.build()`:
   ```smali
   # Before:
   iget-boolean v4, p0, L...;->mGroupSummary:Z
   invoke-virtual {v2, v4}, Landroid/app/Notification$Builder;->setGroupSummary(Z)Landroid/app/Notification$Builder;

   # After:
   const/4 v4, 0x0
   invoke-virtual {v2, v4}, Landroid/app/Notification$Builder;->setGroupSummary(Z)Landroid/app/Notification$Builder;
   ```
2. `High-importance notifications channel` patches `RedditNotificationManagerFacade$createNotificationChannels$1`:
   ```smali
   # Before:
   const/4 v4, 0x3
   const-string v5, "notifications"
   invoke-direct {v2, v5, v3, v4}, Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V

   # After:
   const/4 v4, 0x3
   const-string v5, "notifications"
   const/4 v4, 0x4
   invoke-direct {v2, v5, v3, v4}, Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V
   ```

See [AGENTS.md](AGENTS.md) for register invariants, ADB/ETW diagnostic commands, and release maintenance steps.

</details>

## License

Licensed under the [GNU General Public License v3.0](LICENSE).
