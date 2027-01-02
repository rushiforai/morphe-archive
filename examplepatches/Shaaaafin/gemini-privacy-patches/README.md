# Gemini Privacy & Work Profile Patches

Patches for use with [Morphe](https://morphe.software) that make the **Gemini app work inside an Android work
profile** (Shelter, Island, Insular, Samsung Secure Folder, …) — signing in with **microG** instead of Google Play
services.

Normally the Google app refuses to run Gemini in a managed profile ("use your personal profile", errors 19 / 900009)
or sends you to the web app. These patches install the Google app and the Gemini app as **separate clones**
("Google (Morphe)" and "Gemini (Morphe)") that work in the profile, next to the original apps.

The patches find their targets by stable strings and code structure, not by obfuscated names, so they are expected
to keep working with new app versions. If Google changes something, a patch fails with an error instead of producing
a broken app.

### How to use these patches

Import the `.mpp` bundle in Morphe Manager under **Sources → Local**. Use the same bundle for both apps.

<!-- SOURCE_LINK_START -->
[Add to Morphe](https://morphe.software/add-source?github=Shaaaafin/gemini-privacy-patches) · [GitHub repository](https://github.com/Shaaaafin/gemini-privacy-patches)
<!-- SOURCE_LINK_END -->

## 📋 Requirements

- [Morphe microG 8.0.1](https://github.com/MorpheApp/morphe-microg/releases/tag/8.0.1)
  (`app.morphe.android.gms`) installed **in the work profile**, with your Google account added there.
  MicroG-RE 7.x (`app.revanced.android.gms`) is also supported via the **microG version** option.
- The original **Google** app and **Gemini** app (they stay installed; they are only the source for patching).
- Morphe Manager (or Morphe Desktop).
- Android 11 or newer on an ARM64 device for the supported Google companion builds.

## 🚀 Setup

1. In Morphe Manager, patch the **Google** app with this bundle (all default patches).
   Under **microG support → microG version**, choose the installation holding your account. Morphe microG 8.x
   is the default. Select MicroG-RE 7.x for the previous package. The choice is made when patching the Google app.
   Do **not** additionally enable the official "Clone app" patch — cloning is already included.
2. Patch the **Gemini** app with this bundle. Supply a complete APK or full APKM/XAPK for both apps so Morphe merges
   the density and other resource splits before patching. The patcher rejects base APKs with required splits and
   bundles missing the known launcher or account splash resources.
3. Install both, then make them available in the work profile (e.g. Shelter → "Clone to work profile").
   microG must be present in the same profile.
4. In the work profile, open **Gemini (Morphe)** and sign in. Allow the account / microG permissions when asked.

Start the work-profile app with **Gemini (Morphe)**. The optional *Hide launcher icon* patch hides the Google clone's
launcher icon.

### Moving from MicroG-RE 7.x to Morphe microG 8.x

Install both in the same profile while migrating. Add your account in the new microG, then patch the original
Google app with the 8.x option and update the clone with the same signing key. The existing patched Gemini
launcher can open the updated clone. If Android stops prompting after a denial, open **Google (Morphe) →
App info → Permissions** and review microG Extended Access. Keep 7.x while any other app still depends on
`app.revanced.android.gms`. Each clone uses one microG package at a time.

## Client telemetry

The default **Disable client telemetry** patch drops Clearcut submissions and Google Play services client telemetry
transactions while preserving their completion callbacks. It disables Cronet telemetry, the Primes crash receiver,
the RenderNext crash metadata callback, the install-referrer endpoint and Firebase measurement components where
present. It also removes the Google app's advertising ID and ad-attribution permissions.

The build disables the Lens federated analytics example store and applies Firebase analytics, performance,
automatic crash-reporting and advertising opt-outs to both apps. It removes additional advertising-services
permissions, defaults advertising and analytics consent settings to denied, and disables delivery-metrics export.

## Device access

Five default patches restrict the Android capabilities available to the apps:

- **Block personal data access** removes local contacts, calendar, SMS, call log, phone state and browser-history
  permissions. The account permission needed for microG remains available for sign-in.
- **Block location and nearby devices** removes location, activity recognition, Bluetooth, nearby Wi-Fi and NFC
  permissions. Google may still infer an approximate location from network or account information.
- **Restrict app visibility** removes unrestricted installed-app visibility, usage statistics, task inspection and
  cross-profile permissions. Android can still expose system packages and explicitly visible apps.
- **Restrict media library access** removes device-wide storage and media permissions. Android's document or photo
  picker can provide individual file access when a user selects an item.
- **Disable system assistant access** disables operating-system assistant, notification listener and voice keyboard
  registration and removes privileged background audio and overlay permissions. Screenshot observer registration and
  unregistration are suppressed so Android cannot report screenshots to Gemini through those callbacks.

The optional **Block camera and microphone** patch also removes in-app camera and microphone access. Leave it
disabled for voice input and camera functionality. Gemini can still receive files that the user explicitly selects
and sends.

The restrictions apply to the patched clones. Google account history, connected-app access and microG's own
permissions are controlled separately. Basic chat requires a network connection.

## Privacy scope

Gemini uses Google servers for sign-in and chat. This patch covers the client reporting paths listed above.
Device traffic, microG's own traffic and Google's server-side logging were outside the APK verification.

## Thinking-level selector

The default **Restore thinking-level selector** patch enables the native display flag on older Google builds.
Newer Google builds have removed this flag and use the native thinking-level menu. The patch verifies the menu's
model and option-list code on the tested newer builds. Gemini populates the menu from the account's server-provided
options and availability.

## 🔄 Updating

When the original Google or Gemini app gets updated, patch it again in Morphe Manager and install it as an update of
the clone. Keep the same Manager signing key (back it up: Manager → Settings → export keystore); with another key the
clone has to be uninstalled first and you have to sign in again.

## 🩹 Patches list

🧪 marks experimental versions. They must be explicitly selected for testing until their on-device behavior is verified.

<!-- PATCHES_START EXPANDED -->
> **[v1.2.1](https://github.com/Shaaaafin/gemini-privacy-patches/releases/tag/v1.2.1)** · `main` · 16 distinct patches
<details open>
<summary>📦 Google&nbsp;&nbsp;•&nbsp;&nbsp;15 patches</summary>
<br>

**Package name:** `com.google.android.googlequicksearchbox`

**🎯 Supported versions:**

| 17.86.11.sa.arm64 | 17.85.20.ve.arm64 | 🧪&nbsp;17.84.16.ve.arm64 | 17.72.17.ve.arm64 | 17.70.11.ve.arm64 |
| :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | Default | ⚙️&nbsp;Options |
|----------|----------------|---------|-----------|
| Allow work profile | Lets Gemini run in a work profile (Shelter, Island, Secure Folder) instead of asking to use the personal profile (errors 19 and 900009) or opening the web app. | On |  |
| Block camera and microphone | Removes camera and microphone permissions. Voice input, Gemini Live audio/video and taking photos inside the app will be unavailable. | Off |  |
| Block location and nearby devices | Removes device location, activity recognition, Bluetooth, nearby Wi-Fi and NFC access. Location-based answers and nearby-device features may be limited. | On |  |
| Block personal data access | Prevents access to contacts, calendars, SMS, call logs, phone identifiers and browser history. Disables local phone and SMS actions. Account access for microG sign-in is retained. | On |  |
| Disable client telemetry | Drops Clearcut and Google Play services client telemetry events, disables Primes crash uploads, Cronet telemetry, RenderNext crash metadata, measurement and install attribution. Removes advertising ID and attribution permissions, disables Lens federated analytics, and opts out of Firebase reporting. | On |  |
| Disable system assistant access | Removes background hotword privileges, overlays, notification access and screenshot detection. Disables registration of system assistant, voice keyboard, notification listener and call services. | On |  |
| Hide launcher icon | Removes the app's icon(s) from the launcher. Useful for the cloned Google app, which is only opened through Gemini. | Off |  |
| Refresh stalled chats | Uses Gemini's existing 15-second refresh timer for pending replies with no polling schedule. Reloads the last turn in the open chat without resending the prompt. | On |  |
| Request microG permissions | Asks for account access and microG extended access when Gemini starts, so signing in works without granting them manually. | On |  |
| Restore thinking-level selector | Enables the thinking level menu on older builds and verifies the native menu on newer builds. Uses only the thinking levels supplied by Gemini. | On |  |
| Restrict app visibility | Removes unrestricted installed-app queries, package size queries, usage statistics, task inspection and cross-profile access. Android still exposes essential system and explicitly queried apps. | On |  |
| Restrict media library access | Removes shared-storage and media-library permissions. Files selected through Android's system picker can still be accessed through the URI granted by the user. | On |  |
| Skip uncertified device warning | Skips the local "device is not Play Protect certified" screen that the bundled Google Play services client shows with microG. Does not change any device or server certification state. | On |  |
| Unlock update-required chats | Keeps the input field and hides the "Update required for this conversation" card ("App aktualisieren") that the server shows for some chats. The patched app cannot be updated from the Play Store, so this card would otherwise block these chats for good. | On |  |
| microG support | Installs the Google app as a separate clone that signs in with Morphe microG 8.x or MicroG-RE 7.x instead of Google Play services. microG must be installed in the same profile. | On | • microG version |

</details>

<details open>
<summary>📦 Gemini&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**Package name:** `com.google.android.apps.bard`

**🎯 Supported versions:**

| 1.0.411.1041356000.0-release | 1.0.1029085851 | 1.0.995038376 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | Default | ⚙️&nbsp;Options |
|----------|----------------|---------|-----------|
| Disable client telemetry | Drops Clearcut and Google Play services client telemetry events, disables Primes crash uploads, Cronet telemetry, RenderNext crash metadata, measurement and install attribution. Removes advertising ID and attribution permissions, disables Lens federated analytics, and opts out of Firebase reporting. | On |  |
| Open cloned Google app | Installs Gemini as a separate clone that opens the patched Google app (patch the Google app with this bundle too). | On |  |
| Restrict app visibility | Removes unrestricted installed-app queries, package size queries, usage statistics, task inspection and cross-profile access. Android still exposes essential system and explicitly queried apps. | On |  |

</details>

<!-- PATCHES_END -->

## Build verification

### Clone and sharing checks

On Google 17.86.11.sa.arm64, the local build redirects file shares, provider lookups and custom permission
checks to the declarations of the cloned app. The search companion now normalizes cached process names on
both branches of the lookup. A Pixel 7a work profile opened Google (Morphe) directly and reached the Android
share sheet from a Gemini Deep Research report. The provider remains private and grants temporary URI access.

To check a build with JDK 21 and Android SDK Build Tools on PATH, run
`python3 patches/src/test/verify_clone_references.py original.apk patched.apk --morphe path/to/morphe-desktop-all.jar`.
This checks the packaged manifest, Gemini's export and attachment paths, DEX references and process-name branches.

### Earlier builds

Google 17.86.11.sa.arm64 (301855509, Android 11+, nodpi) passed all 12 default patches with Morphe
Desktop 2.9.0 and 2.3.0. The MicroG-RE 7.x build also passed with the two optional patches enabled.
The 8.0.1 build launched through Gemini in a work profile, connected to the Morphe microG services,
and displayed the signed-in thinking-level menu. The clone disables the Google Search widget receiver on
this specific build because it crashed on package update. The original Google app retains its widgets.

Run `python3 patches/src/test/verify_microg.py patched-google.apk app.morphe` with Android SDK
`aapt` on PATH to check the manifest, privacy permissions and injected DEX references. For the 7.x build,
use `app.revanced` as the second argument.

The local dev.5 release was built from seven Google-signed inputs with Morphe Desktop 2.6.3 and fingerprint
validation enabled. The newest pair also passed patching with Desktop 2.3.0. All final APKs passed signature,
alignment, archive integrity, manifest privacy and resource checks. The optional camera/microphone and companion
launcher-icon patches passed a combined build. Two deliberately incomplete input bundles were rejected.

Gemini 1.0.411.1041356000.0-release and Google 17.85.20.ve.arm64 were installed in place on a Pixel 7a work profile
with MicroG-RE 7.6.2. The app opened to chat, displayed the native expanded thinking-level submenu and changed
the active model from Helium High to Helium Medium and back. The Photos button opened Android's scoped photo
picker. Android's installed permission list confirmed the sensitive permissions were absent. The prior
Gemini 1.0.1029085851 and Google 17.72.17.ve.arm64 pair had passed the same launch, thinking-level and picker
checks in dev.4.

Chat response delivery, Google 17.84.16.ve.arm64, the oldest pair, optional strict settings on a physical device
and full live network traffic still require runtime verification.

## Publishing the patch source

Use a fork or new public repository with the existing `.github/workflows/release.yml` and `.releaserc` release
automation. Automated release commits use the repository owner’s GitHub identity. The release author and
repository identity derive from the repository configured in GitHub Actions. The
workflow builds the patch bundle, generates matching patch and download metadata, and produces the add-source
link. For local Gradle builds, `-Pgwp.repository=OWNER/REPOSITORY` can set the optional repository identity.

The local `patches-bundle.json` is empty until the first published release. Users can import the local `.mpp`
immediately. Distribute source and patch bundles through the repository and retain the original license and credits.

## ⚠️ Known issues

- Assistant features outside the Gemini app (overlay, "Hey Google", assist gesture) are not covered.
- Android 10+ may show an "app info" placeholder icon for apps without launcher icon; turn it off with
  `adb shell settings put global show_hidden_icon_apps_enabled 0`.

## 🙏 Credits

The work-profile implementation originated with Johannes7k75. The upstream project, related research,
license notices and original authorship are credited below. The original release history is preserved at
[`archive/v1.1.0-original`](https://github.com/Shaaaafin/gemini-privacy-patches/tree/archive/v1.1.0-original).

- [Johannes7k75/gemini-work-profile-patches](https://github.com/Johannes7k75/gemini-work-profile-patches) — the original work-profile patch project and its GPLv3 code.
- [ryuya0124/gemini-microg-patches](https://github.com/ryuya0124/gemini-microg-patches) — the original research on
  running Gemini with microG in a Samsung Secure Folder: which checks block work profiles and how the cloned Google app
  can use microG. The launcher package visibility and error-screen fallback also follow this project's findings.
- [Morphe Patches](https://github.com/MorpheApp/morphe-patches) — the "Clone app" patch is adapted from it (GPLv3).
- [MicroG-RE](https://github.com/MorpheApp/MicroG-RE) / [microG](https://github.com/microg/GmsCore).

This project is not affiliated with Google or the Morphe project.

## 📜 Licence

Gemini Privacy & Work Profile Patches are licensed under the [GNU General Public License v3.0](LICENSE), with the additional
GPL section 7 terms of the [NOTICE](NOTICE).
