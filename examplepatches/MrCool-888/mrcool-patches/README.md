# MrCool Patches

Morphe patches based on [Morphe's patches template](https://github.com/MorpheApp/morphe-patches-template).

MrCool Patches is an independent project and is not affiliated with or endorsed by the developers or publishers of any apps it patches.

## Downloads

Get the Morphe patch bundle from the [latest stable release](https://github.com/MrCool-888/mrcool-patches/releases/latest). Release notes identify the app builds supported by each bundle and any supplied patched APKs. The watch app is also available from [OpenBubbles Wear releases](https://github.com/MrCool-888/OB-wearos/releases/latest).

Add `https://github.com/MrCool-888/mrcool-patches` as a patch source in Morphe Manager, then select the patches you want for your app.

<!-- PATCHES_START -->
> **[v1.13.0](https://github.com/MrCool-888/mrcool-patches/releases/tag/v1.13.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;11 patches total
<details open>
<summary>📦 Smart Launcher&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**Package name:** `ginlemon.flowerfree`

**🎯 Supported versions:**

| 6.6 build 034 |
| :---: |
| Universal APK, version code 660340. |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Auto-lock home screen editing](#auto-lock-home-screen-editing) | Re-locks editing after 15 minutes or when the screen turns off by default. Change these options in Smart Launcher under Settings → Home screen. | • Re-lock after (minutes)<br>• Re-lock when the screen turns off |
| [Enable Pro](#enable-pro) | Enables app features locked behind the subscription paywall. |  |
| [Fix Galaxy Buds3 Pro widget](#fix-galaxy-buds3-pro-widget) | Fixes widget configuration on Samsung One UI 8.5, keeps the layout in sync, and fits the Disconnected status on one line. |  |
| [True app hiding](#true-app-hiding) | Adds a switch under Manage hidden apps. While enabled, the App page menu entry is hidden and a 2-second hold on the All apps title opens Hidden apps. |  |

</details>

<details open>
<summary>📦 OpenBubbles&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**Package name:** `com.openbubbles.messaging`

**🎯 Supported versions:**

| 2.0.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Classic reply menu](#classic-reply-menu) | Adds inline replies and a separate swipe direction switch in OpenBubbles Settings → Morphe patches. |  |
| [Export chat](#export-chat) | Saves a chat’s messages and available photos and videos as a ZIP from its conversation settings. |  |
| [Ready for messages notification control](#ready-for-messages-notification-control) | Adds a setting to hide or show the background connection notification independently of the Wear bridge. |  |
| [Retry iMessage send timeouts](#retry-imessage-send-timeouts) | Automatically resends a timed-out iMessage as a new message once and replaces the failed bubble. Adds a switch in OpenBubbles Settings → Morphe patches. |  |
| [Wear companion bridge](#wear-companion-bridge) | Embeds the Wear companion in OpenBubbles and adds a background notification control. |  |

</details>

<details open>
<summary>📦 Icon Pack Studio&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `ginlemon.iconpackstudio`

**🎯 Supported versions:**

| 3.0 build 000 Unrestricted |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro](#unlock-pro) | Unlocks Pro features and Pro community packs, and removes the Get Pro upsell. |  |

</details>

<details open>
<summary>📦 Wallpaper Studio&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `net.smartlauncher.wallpaperstudio`

**🎯 Supported versions:**

| 1.0 build 013 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro](#unlock-pro) | Unlocks Pro features, removes the paywall and disables analytics tracking. |  |

</details>

<!-- PATCHES_END -->

## Patch usage

### Auto-lock home screen editing

Select the optional patch in Morphe to enable auto-lock by default.
Editing re-locks 15 minutes after you manually unlock it or when the screen turns off, whichever comes first.
Open **Settings → Home screen → Auto-lock home screen editing** to change the timeout (0 disables the timer),
toggle screen-off locking, or turn off auto-lock. Tap **Save** to apply changes immediately.

Turn on **Allow app menus while locked** in the same dialog to long-press an app on the
home screen or in the app drawer, including **All apps** and sorted categories.
Choose **Get details** (App Info), **Play Store**, or **Uninstall**. If the popup shows app
shortcuts, tap its gear to see these actions. Apps in other profiles only get **Get details**.
Icons and widgets stay locked. This switch defaults to off and works even when automatic
re-locking is off.

### Fix Galaxy Buds3 Pro widget

When the Buds widget is in a stack, the patch uses the stack's current dimensions when
the launcher reports a size or refreshes the widget. This keeps a narrow page measurement
from switching a 4×1 stack to the compact layout. Resizing the stack to 1×1 still works.

### Smart Launcher version support

Smart Launcher 6.6 build 034 (universal APK, version code 660340) is the only supported version.
**Auto-lock home screen editing**, **Enable Pro**, **Fix Galaxy Buds3 Pro widget**, and
**True app hiding** are supported.

**Re-signed copies.** The patches include the shared signature-check bypass. Morphe
applied each patch separately and all four together to the stock build 034 APK with
strict fingerprint validation, and re-patching the UI patches made no further DEX
changes. Build 034 startup and in-app behavior remain unverified on a device or emulator.

### Icon Pack Studio

Use the universal **3.0 build 000 Unrestricted** APK (version code 300000). Select **Unlock Pro**
in Morphe to unlock Pro features and Pro community packs and hide the **Get Pro** upsell.
[Build 000 validation](docs/VALIDATION-IPS-3.0.0.md)

### OpenBubbles

The watch app is developed separately in [OB-wearos](https://github.com/MrCool-888/OB-wearos).
The OpenBubbles bridge is embedded in the patched phone app; no standalone phone companion is built.
The Ready for messages notification control can be selected without the Wear bridge. Open OpenBubbles
Settings → Morphe patches → Hide ready-to-receive notification to open Android's Background connection
channel settings, then turn that channel off or on. This does not turn off incoming message notifications.
The Wear bridge patch also includes this control for compatibility with existing patched installations.

Select **Classic reply menu** in Morphe to add two switches under **OpenBubbles → Settings → Morphe patches**.
**Classic reply menu** keeps replies in the main chat and opens the keyboard. Android Back cancels the reply and keeps the draft.
**Reverse swipe-to-reply** makes incoming messages swipe left and outgoing messages swipe right, with either reply view.
Both switches default to on. Tap **Restart OpenBubbles** after changing either switch.

#### OpenBubbles compatibility

The current OpenBubbles patches target **2.0.0, version code 20002304** on ARM64 and ARMv7. For a 64-bit-only phone, use the ARM64 app bundle with its matching ABI and density splits. Older patch releases retain their original build requirements.

#### Export chat

With **Export chat** selected in Morphe, open a chat, tap its name, and choose **Conversation → Export chat**.
Choose where to save the ZIP in Android’s file picker. The archive includes `messages.json` and the photos and videos
OpenBubbles can read or download for that chat. The transcript lists any unavailable media. Messages come from
the phone’s local history, so the export can run while iCloud sync is offline.

The signed single phone APK updates our existing patched installation in place using the same signing key. A stock installation must use its original signer for an in-place update.

The Wear companion bridge sends watch notifications while the phone is locked and synchronizes dismissal of matching phone and watch notifications. To check the connection, select the Wear companion bridge in Morphe and tap **Send test notification** at the bottom of OpenBubbles Settings → Morphe patches. The test does not send a real message.

The bridge serves each image in a photo collection on demand. OpenBubbles Wear 3.2.0-dev.3 adds the collection viewer.

### Wallpaper Studio

The Wallpaper Studio patch unlocks Pro on **1.0 build 013** (version code 100130),
closes the paywall, and disables Firebase Analytics collection. Play Billing and
stored purchase data are untouched; see
[build 013 validation](docs/VALIDATION-WALLPAPER-STUDIO-1.0.013.md).


## Build

Use JDK 21, Python 3, and Android SDK 35. Follow Morphe's development setup for GitHub Packages
credentials (`gpr.user` / `gpr.key`, or `GITHUB_ACTOR` / `GITHUB_TOKEN` with read:packages).
GitHub Actions uses the template's repository-scoped token. Keep personal credentials out of this repository.

```sh
./gradlew :patches:test :extensions:smartlauncher:widgetTest :patches:buildAndroid
```

The bundle is `patches/build/libs/patches-<version>.mpp`. Apply it with Morphe Desktop/Manager.
Add this repository as a patch source in Morphe Manager to receive updates.
Each release includes the combined `.mpp`. Check the release's asset list for any signed APKs and SHA-256 checksums.
Smart Launcher release APKs keep the signing key used by the supplied build 024 APK.
OpenBubbles phone/watch APKs keep their separate, existing shared key.
The public certificate pins are in `apk-signing-certificates.json`; private keys stay local.
The `.mpp` contains patch code, not an APK signing key. When patching manually, select the
key matching that app's installed APK. Using the supplied APKs preserves our per-app signing policy.
The older Manager-signed/MAX-version-code launcher requires its original key/version-code policy.
OpenBubbles and the watch must use the same application ID and signing certificate for Wear Data Layer.
Preserve the existing phone installation's signing key and APK format; do not uninstall or clear data.

## Rebuilding the OpenBubbles extension

The checked-in `openbubbles-wear.mpe` contains the bridge and its added dependencies; the payload audit
excludes stock app classes. A source digest and artifact checksum reject stale or modified binaries.
The original APK, derived host class fixture, signing material, and device data are not stored here.
Changing the bridge requires a local rebuild with JDK 17 and the compile-only stock-derived fixture at
`integrations/openbubbles/work/openbubbles-classes-v52.jar`. Derive it from the
OpenBubbles 2.0.0 build 20002304 base APK using the integration instructions.
It is a developer input and must remain local. See the integration README for extraction and checks.

```sh
cd integrations/openbubbles
./gradlew :protocol:test :bridge:testDebugUnitTest :extension:test :extension:buildExtension
python -m unittest discover -s scripts
python verify-extension.py --refresh
```

Commit the regenerated MPE and `extension-lock.json` together with the source changes.

## Development and releases

Work on `dev`; `feat:` and `fix:` commits use the template's semantic release workflow.
Merge `dev` into `main` without squashing for stable releases. Release metadata and the patch list are generated.
Before uploading APK assets, verify their package names and pinned signing certificates:

```sh
python scripts/verify-apk-signatures.py /path/to/release --java /path/to/java --build-tools /path/to/android-sdk/build-tools/35.0.0
```

Retain the existing Smart Launcher release key for future builds; stop if it is unavailable.
Changing a patch does not require changing an app's signing key. Keep OB's existing key for both phone and watch.
The ordinary bundle build requires no stock app files or other repository checkout.
The isolated `integrations/openbubbles` build keeps the tested bridge dependency/linkage audit.
Its `protocol` source is the same v4 wire contract as OB-wearos; synchronize both copies when changing it.

## Attribution and license

GPL-3.0; see LICENSE and NOTICE. Template: MorpheApp/morphe-patches-template.
The Smart Launcher Pro and signature compatibility patches are adapted from hoo-dles/morphe-patches
(copyright 2026 Hoo-dles), revision `1f9d0da03804edd5a2e8642de6fc964814de9dd4`.
The Icon Pack Studio Unlock Pro patch is adapted from RookieEnough/De-Vanced (GPL-3.0), revision
`724aa1e62eb957b8bd9b1fd8a62101db80990bdb`, which forked ReVanced Patches.
The Buds3 widget fix was developed for this project. The launcher features can be selected independently.
The watch application source belongs in OB-wearos, not this patch bundle.
