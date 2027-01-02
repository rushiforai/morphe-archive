<div align="center">

# gdiscover-lawnchair-morphe

**Morphe patch bundle for side-by-side Google Discover (`-1`) integration via MicroG/GmsCore *and* quality-of-life fixes for Lawnchair Launcher.**

[![Latest Release](https://img.shields.io/github/v/release/kartikbillimoria/gdiscover-lawnchair-morphe?label=release&color=blue)](https://github.com/kartikbillimoria/gdiscover-lawnchair-morphe/releases/latest)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-green.svg)](LICENSE)
![Google App](https://img.shields.io/badge/target-Google%20App-4285F4?logo=google&logoColor=white)
![Lawnchair](https://img.shields.io/badge/target-Lawnchair-3DDC84?logo=android&logoColor=white)

[Quick Start](#quick-start) · [Google App Patches](#google-app-discover-patches) · [Lawnchair Patches](#lawnchair-patches) · [Prerequisites](#prerequisites--compatibility) · [CLI Usage](#morphe-desktop-cli-v29) · [FAQ](#troubleshooting--faq)

</div>

> **Renamed in `v2.0.0`:** Previously published as `gdiscover-morphe` (`gdiscover-morphe-1.8.0.mpp`). GitHub redirects old repo URLs automatically; starting with `v2.0.0`, release bundles are named `gdiscover-lawnchair-morphe-x.y.z.mpp` and Lawnchair's *Open web searches in Custom Tabs* patch is renamed to *Open web search in Google App or Custom Tabs*.

---

## Overview

This single `.mpp` patch bundle targets **two apps** independently — patch either one or both:

| Target App | What You Get |
| :--- | :--- |
| **Google** (`com.google.android.googlequicksearchbox`) | Restores the native `-1` **Google Discover** swipe feed in third-party launchers (Lawnchair, Nova, etc.) via a **side-by-side, Discover-only** package authenticated with Morphe MicroG / ReVanced GmsCore / microG — **no root, no Shizuku, and no downgrading the stock Google App.** |
| **Lawnchair** (`app.lawnchair*`) | **10 optional patches** for Discover card taps (Android 14–17 QPR1), dock search mic with Gemini, web search in Google App/Custom Tabs, reordering or hiding Play Store search, adding drawer folders to home, adding drawer apps to folders, inline drawer folder rename/delete, drag-and-drop icon reordering in drawer folders, and quick **"Hide app"** in the app drawer. |

---

## Quick Start

### Morphe Manager / Morphe Desktop (Recommended)

<a href="https://morphe.software/add-source?github=kartikbillimoria/gdiscover-lawnchair-morphe">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="44">
</a>

1. Click **Add to Morphe** above, or open **Morphe Manager** / **Morphe Desktop** → **Settings / Sources** → **Add Source**.
2. Add the GitHub source:
   ```text
   kartikbillimoria/gdiscover-lawnchair-morphe
   ```
   *(Or paste the raw bundle URL directly:)*
   ```text
   https://raw.githubusercontent.com/kartikbillimoria/gdiscover-lawnchair-morphe/main/patches-bundle.json
   ```
3. **To patch Google Discover:**
   - Select **Google** (`com.google.android.googlequicksearchbox`) and pick a **monolithic** (non-split) APK.
   - Keep the 4 default patches enabled (`Allow third-party launchers`, `GmsCore support`, `Fix Discover feed pagination`, `Launcher relay for link launches`), patch, and install.
   - Enable **Google Discover (MicroG)** (`app.morphe.android.googlequicksearchbox`) in your launcher's feed provider settings.
4. **To patch Lawnchair *(optional)*:**
   - > **Back up your Lawnchair settings first!** Re-signing the APK means you must uninstall the original Lawnchair before installing the patched one.
   - Select your Lawnchair APK and toggle **whichever optional Lawnchair patches you want** (all Lawnchair patches are **disabled by default** so nothing changes unless you opt in).
   - Patch, uninstall the original Lawnchair, install the patched APK, and restore your backup.

*(Prefer manual import? Download `gdiscover-lawnchair-morphe-x.y.z.mpp` from [Releases](https://github.com/kartikbillimoria/gdiscover-lawnchair-morphe/releases) and import it into Morphe Manager / Desktop.)*

---

## Google App (Discover) Patches

Target package: `com.google.android.googlequicksearchbox` (**Google**)

| Patch | Default | Summary |
| :--- | :---: | :--- |
| **`Allow third-party launchers`** | Enabled | Lets non-system launchers (Lawnchair, Nova, etc.) bind to `DrawerOverlayService` without root, Lawnfeed, or `FLAG_DEBUGGABLE`. |
| **`GmsCore support`** | Enabled | Produces a side-by-side Discover-only package powered by Morphe MicroG / ReVanced GmsCore / microG so your stock Google App stays untouched and auto-updating. |
| **`Fix Discover feed pagination`** | Enabled | Fixes the stalled bottom loading spinner and scroll resets when paging past Page 1. |
| **`Launcher relay for link launches`** | Enabled | On Android 17 QPR2+, relays Discover card link taps to compatible launchers over transaction `30` so links launch under the exempt home-app UID (falls back cleanly elsewhere). |
| **`Enable in-app Custom Tabs (experimental)`** | Disabled | Unlocks **Settings → Other settings → Open web pages in the app** to open Discover cards in Chrome Custom Tabs instead of full Chrome tabs. |

<details>
<summary><strong>Options & technical details for Google App patches</strong></summary>

#### `Allow third-party launchers`
- Patches `DrawerOverlayService.onBind` to set `FLAG_SYSTEM` on the local `ApplicationInfo.flags` copy while keeping `getPackagesForUid(port)` and `Binder.getCallingUid()` checks intact.
- Works on both `17.32.x` and `17.83+` — no separate Lawnfeed companion APK needed.

#### `GmsCore support`
| Option | Default | Values / Notes |
| :--- | :--- | :--- |
| `gmsCoreVendorGroupId` | `app.morphe` | Presets: `app.morphe` ([Morphe MicroG 8.0+](https://github.com/MorpheApp/MicroG-RE)), `app.revanced` ([ReVanced GmsCore](https://github.com/ReVanced/GmsCore) / legacy MicroG-RE), `com.google` (upstream [microG GmsCore](https://github.com/microg/GmsCore)), `com.mgoogle` (Vanced microG). |
| `packageName` | `app.morphe.android.googlequicksearchbox` | Package name for the side-by-side Discover provider. |
| `discoverOnly` | `true` | Hides duplicate launcher icons and strips AppWidgets, Voice/Hotword/Assistant/Car/IME services, and implicit Assistant/Search intent filters so nothing conflicts with stock Google App. |

Under the hood, it:
- Renames `<manifest package>`, all `<permission>` declarations/references, and all `<provider>` authorities.
- Injects `SPOOFED_PACKAGE_NAME`, `SPOOFED_PACKAGE_SIGNATURE`, and `MICROG_PACKAGE_NAME` metadata.
- Rewrites GMS package/authority/account-type strings and multiprocess names (`com.google.android.googlequicksearchbox:*`) along with their Java `String.hashCode()` literals.
- Bypasses `GooglePlayServicesUtilLight.isGooglePlayServicesAvailable`, `GoogleSignatureVerifier`, and the GMS Compliance kill-switch.
- Strips Android 17 (SDK 37)-only XML attributes/refs (`intentMatchingFlags`, `<memory-budget>`, `voice_interaction_service` assist attrs, `values-v37` private color refs) so `aapt2` links cleanly on SDK 35 frameworks.

#### `Fix Discover feed pagination`
- Enables the `com.google.android.libraries.search.googleapp.device` Phenotype boolean flag `"45619465"` (`true` by default on `17.83+`, `false` in unauthenticated `17.32.x` builds).
- Preserves stable `topLevelContentId`s so scroll anchor lookup succeeds past Page 1.

#### `Launcher relay for link launches`
- On Android 17 QPR2+, relays `http`/`https` card-tap `startActivity` calls over `ILauncherOverlayCallback` (transaction code `30`) so compatible launchers perform the launch under the exempt home-app UID.
- Falls back to direct `startActivity` on unsupported launchers or pre-QPR2 Android.

#### `Enable in-app Custom Tabs (experimental)`
- Forces `isFirstRunDone = true` and minimum Chrome CCT API version `>= 5` (without claiming `>= 7` `ampcct` or `>= 26` features), and returns `AVAILABLE` from the static availability mapper so stale cached state unlocks immediately.
- Bypasses Chrome's first-party `extraCommand` (`getSignature`, `isFirstRunDone`) restriction.

</details>

---

## Lawnchair Patches

Supported packages: `app.lawnchair`, `app.lawnchair.nightly`, `app.lawnchair.play`, and `app.lawnchair.debug`.

**All Lawnchair patches are optional (disabled by default)** — enable only the ones you want. They work standalone even if you don't use the Google Discover patches!

| Patch | Default | Upstream Ref | Summary |
| :--- | :---: | :---: | :--- |
| **`Allow Discover activity starts (Android 14-17 QPR1)`** | Disabled | [lawnchair#7694](https://github.com/LawnchairLauncher/lawnchair/pull/7694) | Fixes silent Discover card-tap blocking on Android 14–17 QPR1 without building Lawnchair from source. |
| **`Open web search in Google App or Custom Tabs`** | Disabled | — | Routes App Search web suggestions to the stock Google App (like Pixel Launcher, with Custom Tabs fallback) and opens QSB website launches in Custom Tabs. |
| **`Fix search bar mic for Gemini`** | Disabled | [#7444](https://github.com/LawnchairLauncher/lawnchair/issues/7444) / [#7673](https://github.com/LawnchairLauncher/lawnchair/issues/7673) | Fixes the dock search bar mic opening and immediately closing when Gemini is enabled, and prevents the App Search `EditText` from overlapping the mic icon. |
| **`Put web search before Play Store search`** | Disabled | — | Reorders App Search action rows so **"Search on Google"** appears above **"Search for more apps"**. |
| **`Add app drawer folders to home screen`** | Disabled | [#5975](https://github.com/LawnchairLauncher/lawnchair/issues/5975) | Adds an **"Add to home screen"** action when long-pressing an app drawer folder, placing a copy of the folder and all its apps onto the workspace. |
| **`Add app drawer apps to folder`** | Disabled | — | Adds an **"Add to folder"** action when long-pressing an app in the app drawer, with multi-select folder checkboxes and inline **"New folder"** creation. |
| **`Rename and delete drawer folders inline`** | Disabled | — | Adds **"Rename folder"** and **"Delete folder"** actions when long-pressing an app drawer folder (updating live without opening Settings). |
| **`Reorder icons in drawer folders`** | Disabled | — | Enables dragging and dropping icons to rearrange apps inside custom app drawer folders, saving the new order live. |
| **`Hide app from app drawer`** | Disabled | — | Adds a 1-tap **"Hide app"** option when long-pressing an app in the app drawer, plus long-pressing the empty drawer search bar to open **Hidden apps**. |
| **`Hide Play Store search row`** | Disabled | — | Removes the **"Search for more apps"** (Play Store) row from App Search results while keeping web search. |

<details>
<summary><strong>Options & technical details for Lawnchair patches</strong></summary>

#### `Allow Discover activity starts (Android 14-17 QPR1)`
- Injects `Context.BIND_ALLOW_ACTIVITY_STARTS` (`0x200`, guarded by `SDK_INT >= 34`) right before `Context.bindService(...)` in Lawnchair's `BaseClientService.connect()` (matched via `"Unable to connect to overlay service"`, safe under R8 obfuscation and `byte`-shrunk `mFlags`).
- **Android 17 QPR2+ note:** Use a Lawnchair build containing [LawnchairLauncher/lawnchair#7694](https://github.com/LawnchairLauncher/lawnchair/pull/7694) (transaction `30` relay support) paired with this bundle's `Launcher relay for link launches` patch.

#### `Open web search in Google App or Custom Tabs`
| Option | Default | Notes |
| :--- | :---: | :--- |
| `useGoogleApp` | `true` | Opens App Search web suggestions in the stock Google App via `ACTION_WEB_SEARCH` + `query` extra + `FLAG_ACTIVITY_NEW_TASK`, falling back to a Custom Tab if unavailable. Disable to always open web suggestions in a Custom Tab. |

- Also attaches the standard Custom Tabs session extra (`android.support.customtabs.extra.SESSION` = `null` `IBinder`) and drops `FLAG_ACTIVITY_CLEAR_TASK` in `QsbSearchProvider.createWebsiteIntent()` for website fallback launches.

#### `Fix search bar mic for Gemini`
| Option | Default | Presets |
| :--- | :--- | :--- |
| `micMode` | `gemini_gateway` | `gemini_gateway` (Google App's exported `GeminiGatewayActivity` via `com.samsung.android.intent.action.AI_ASSIST`), `voice_assist` (`ACTION_VOICE_ASSIST`), `assist` (`ACTION_ASSIST`), `gemini_app` (`com.google.android.apps.bard`). |

- Replaces the broken `ACTION_VOICE_COMMAND` intent sent to `HandsFreeActivity` in `QsbSearchProvider.handleCreateVoiceIntent()` — **only for the Google provider** (other search providers keep `ACTION_VOICE_COMMAND`).
- Also fixes the opened search window (`AllAppsSearchInput`) where the `EditText` overlay covers the mic button (`search_container_all_apps.xml` leaves only `44dp` end clearance while `MIC` sits at `56dp–112dp`) by raising `marginEnd` to `100dp` on both `input` and `hint` in `onFinishInflate()`.

#### `Put web search before Play Store search`
- Calls `Collections.swap(targets, 0, 1)` in `ActionsSectionBuilder.build()` when both rows are present so **"Search on Google"** appears first and **"Search for more apps"** appears second.

#### `Add app drawer folders to home screen`
- Adds an **"Add to home screen"** menu item (reusing Lawnchair's localized `add_to_home_screen` string and `ic_home_screen` icon) when long-pressing an app drawer folder.
- Copies the folder (preserving its title with `FLAG_MANUAL_FOLDER_NAME`) and all of its items (`AppInfo.makeWorkspaceItem()` / `WorkspaceItemInfo`, including apps already on the workspace).
- Places the copy in the first vacant cell (or creates a new workspace screen if full) via `ModelWriter`, binds it via `Launcher.bindItemsAdded()`, and returns to the home screen.

#### `Add app drawer apps to folder`
- Targets **Lawnchair 16** builds (verified on `16 Beta 1` and `16-dev Nightly`).
- Hooks `PopupContainerWithArrow.showForIcon()` (replacing the `populateAndShowRows()` call so existing branch targets and stacked shortcut patches both run) to append an **"Add to folder"** `SystemShortcut` for main-profile app drawer icons (`AppInfo`, `CONTAINER_ALL_APPS` / `CONTAINER_ALL_APPS_PREDICTION`) when custom drawer folders (`pref_drawerList`) are enabled.
- Reuses Lawnchair's `ic_folder` drawable (falling back to `ic_edit`) without editing `resources.arsc`, and ships the dialog/threading/SQLite logic in `extensions/lawnchair.mpe`.
- Opens a multi-select dialog of existing drawer folders (pre-checking folders that already contain the app's `ComponentKey`) with an inline **"New folder"** button, updates `Folders`/`FolderItems` transactionally on Lawnchair's live Room `SQLiteDatabase` connection, and triggers `InvalidationTracker.refreshVersionsAsync()` so the drawer updates immediately without recreating the launcher.

#### `Rename and delete drawer folders inline`
- Targets **Lawnchair 16** builds (verified on `16 Beta 1` and `16-dev Nightly`).
- Intercepts `OptionsPopupView.show()` inside `showAppDrawerFolderPopup()` (composing cleanly with **Add app drawer folders to home screen** in either order) to append **"Rename folder"** and **"Delete folder"** actions.
- Updates `Folders`/`FolderItems` through the same shared Room bridge (`LawnchairRoomDb`) and triggers `InvalidationTracker.refreshVersionsAsync()` for immediate live drawer updates.

#### `Reorder icons in drawer folders`
- Targets **Lawnchair 16** builds (`16 Beta 1` and `16-dev Nightly`).
- Enables native drag-and-drop icon reordering inside custom app drawer folders (`container == -1 && id > 0`) by allowing `Folder.onDragStart()`, `isDropEnabled()`, `acceptDrop()`, `completeDragExit()`, `onDrop()`, and `onDropCompleted()` to run for internal drags within the same drawer folder.
- Leaves workspace folders, auto-categorized drawer folders (`id == -1`), single-app drawer folders, and external drops into drawer folders (#7127) untouched.
- Keeps `AppInfo` items intact and stays in `ALL_APPS` on internal drops; restores the original in-memory folder contents if an item is dragged out to the home screen or cancelled.
- Persists updated `FolderItems.rank` values through the shared `LawnchairRoomDb` Room bridge and triggers `InvalidationTracker.refreshVersionsAsync()`.

#### `Hide app from app drawer`
- Targets **Lawnchair 16** builds (verified on `16 Beta 1` and `16-dev Nightly`).
- Hooks `PopupContainerWithArrow.showForIcon()` (stacking cleanly with **Add app drawer apps to folder**) to append a **"Hide app"** `SystemShortcut` for main-profile drawer apps.
- Writes directly to Lawnchair's Jetpack DataStore `hidden_apps` preference (`PreferenceManager2.hiddenApps`), hiding the app immediately and keeping it manageable under **Settings → App drawer → Hidden apps**.
- Also hooks `AllAppsSearchInput.onFinishInflate()` (composing cleanly with **Fix search bar mic for Gemini**) so long-pressing the empty app drawer search bar opens Lawnchair's **Hidden apps** screen directly. Normal text selection is preserved when text is present, and a **Hidden apps / Paste** chooser is shown when the input is focused with clipboard text.

#### `Hide Play Store search row`
- Targets **Lawnchair 16** builds (verified on `16 Beta 1` and `16-dev Nightly`).
- Replaces the `ArrayList.add()` for the Play Store `MarketSearch` target inside `ActionsSectionBuilder.build()` with `nop`, leaving **"Search on Google"** untouched (safe to combine with **Put web search before Play Store search**).

</details>

---

## Prerequisites & Compatibility

### For Google Discover Patches
- **A GmsCore / microG installation** signed into your Google account:
  - **[Morphe MicroG (8.0+)](https://github.com/MorpheApp/MicroG-RE)** (`app.morphe.android.gms`) — recommended on stock Android alongside Google Play Services; works with default options.
  - **[ReVanced GmsCore](https://github.com/ReVanced/GmsCore)** / legacy MicroG-RE (`app.revanced.android.gms`) — set `gmsCoreVendorGroupId` to `app.revanced` (and optionally `packageName` to `app.revanced.android.googlequicksearchbox`).
  - **[microG GmsCore](https://github.com/microg/GmsCore)** (`com.google.android.gms`) — for microG ROMs with signature spoofing; set `gmsCoreVendorGroupId` to `com.google` (and optionally `packageName` to `com.google.android.googlequicksearchbox` if not installing side-by-side).
- **A monolithic (non-split) Google App APK** (`com.google.android.googlequicksearchbox`).
  - Verified versions: `17.32.82.sa.arm64`, `17.83.19.sa.arm64`, `17.86.11.sa.arm64`, `17.88.13.sa.arm64`.

### For Lawnchair Patches
- Any supported Lawnchair variant:
  - `app.lawnchair` (Release / Beta)
  - `app.lawnchair.nightly` (Nightly)
  - `app.lawnchair.play` (Play Store)
  - `app.lawnchair.debug` (Debug)
- No MicroG / GmsCore required unless you are also using the Google Discover feed patches.

### Android Version Matrix for Discover Card Taps
| Android Version | Required Setup |
| :--- | :--- |
| Android 14 – 17 QPR1 | Enable **`Allow Discover activity starts (Android 14-17 QPR1)`** on Lawnchair (no custom build required). |
| Android 17 QPR2+ | Keep **`Launcher relay for link launches`** enabled on Google App + use a Lawnchair build with [PR #7694](https://github.com/LawnchairLauncher/lawnchair/pull/7694). |

---

## `morphe-desktop` CLI (`v2.9+`)

### Patch Google Discover
```bash
java -Xmx8g -jar morphe-desktop-2.9.0-all.jar patch \
  --patches gdiscover-lawnchair-morphe-2.0.0.mpp \
  -o google-discover-microg.apk \
  Velvet.apk

adb install google-discover-microg.apk
```
To also unlock experimental in-app Custom Tabs, add:
```bash
-e "Enable in-app Custom Tabs (experimental)"
```

### Patch Lawnchair
Pick whichever `-e` flags you want:
```bash
java -Xmx4g -jar morphe-desktop-2.9.0-all.jar patch \
  --patches gdiscover-lawnchair-morphe-2.0.0.mpp \
  -e "Allow Discover activity starts (Android 14-17 QPR1)" \
  -e "Open web search in Google App or Custom Tabs" \
  -e "Fix search bar mic for Gemini" \
  -e "Put web search before Play Store search" \
  -e "Add app drawer folders to home screen" \
  -o lawnchair-patched.apk \
  Lawnchair.apk
```

### Connecting Your Launcher to Discover
- **Lawnchair:** Go to **Home screen → Feed provider** and select **Google Discover (MicroG)** (`app.morphe.android.googlequicksearchbox`). Enable **Ignore feed whitelist** if your build doesn't whitelist the custom package.
- **Other launchers:** Any launcher that lets you choose a `com.android.launcher3.WINDOW_OVERLAY` feed provider can bind directly to `app.morphe.android.googlequicksearchbox`.

---

## Troubleshooting & FAQ

- **Can't install patched Lawnchair over existing Lawnchair?**
  Patched APKs are signed with your Morphe signing key, which differs from Lawnchair's official signature. **Back up your Lawnchair settings**, uninstall the existing app, install the patched APK, and restore your backup.
- **Discover card taps do nothing (silent block)?**
  - On **Android 14–17 QPR1**, patch Lawnchair with `Allow Discover activity starts (Android 14-17 QPR1)`.
  - On **Android 17 QPR2+**, make sure Google App was patched with `Launcher relay for link launches` (enabled by default) *and* Lawnchair includes [PR #7694](https://github.com/LawnchairLauncher/lawnchair/pull/7694).
- **Search bar mic still doesn't open Gemini?**
  In `Fix search bar mic for Gemini`, switch the `micMode` option from `gemini_gateway` to `gemini_app` or `voice_assist`.
- **Google App fails to patch or install?**
  Make sure you are using a **monolithic** (`.apk`, not split `.apkm`/`.xapk`) Google App APK matching your device architecture (e.g. `arm64`).

---

## Background: Why Google Discover Broke on `17.83+`

<details>
<summary><strong>Expand technical explanation</strong></summary>

Starting with Google App `17.83.19`, Google tightened `com.google.android.apps.gsa.nowoverlayservice.DrawerOverlayService.onBind` in a way that broke Lawnfeed, Nova Google Companion, and other `FLAG_DEBUGGABLE` bridge apps (see [LawnchairLauncher/lawnfeed#18](https://github.com/LawnchairLauncher/lawnfeed/issues/18)):

```java
// 17.32.82 (old):
if ((flags & FLAG_SYSTEM) == 0 && (flags & FLAG_DEBUGGABLE) == 0) reject();

// 17.83.19 (new — hardcoded, no feature flag):
boolean isSystem = (flags & (FLAG_SYSTEM | FLAG_UPDATED_SYSTEM_APP)) != 0;
boolean isAllowedDebug = (Build.TYPE.equals("userdebug") || Build.TYPE.equals("eng"))
                         && (flags & FLAG_DEBUGGABLE) != 0;
if (!isSystem && !isAllowedDebug) reject();
```

On production unrooted `user` builds, `FLAG_DEBUGGABLE` companions can no longer bind to the stock Google App. This bundle keeps your stock `com.google.android.googlequicksearchbox` (`17.83.19+`) **100% untouched and auto-updating** for Search, Gemini, Voice, Lens, and Pixel Weather, while running a dedicated, Discover-only copy alongside it.

</details>

---

## Building from Source

Requires **JDK 21+** (or JDK 17+) and **Android SDK** (`ANDROID_HOME` with `platforms` installed).

```bash
./gradlew :patches:buildAndroid
```

Output bundle (contains both JVM `.class` files for `morphe-desktop` CLI and `classes.dex` for Morphe Manager on Android, and runs the Android API 26 compatibility check via `animalsniffer`):
```text
patches/build/libs/gdiscover-lawnchair-morphe-2.0.0.mpp
```

To regenerate [`patches-list.json`](patches-list.json) locally:
```bash
./gradlew :patches:generatePatchesList
```

---

## Credits

- Google Discover Morphe patches ported from [gdiscover-revanced](https://github.com/itseyesack/gdiscover-revanced) by [@itseyesack](https://github.com/itseyesack).
- Lawnchair patches and maintenance by [@kartikbillimoria](https://github.com/kartikbillimoria).
- Powered by [Morphe](https://github.com/MorpheApp).

*This repository is an independent, unofficial community patch bundle and is not affiliated with or endorsed by the Morphe project or Lawnchair. See [NOTICE](NOTICE) for naming and attribution terms.*

## License

GNU General Public License v3.0 — see [LICENSE](LICENSE).
