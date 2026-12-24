# Lustx Patches → ChapChap Port

Source: [10kx/lustx-patches](https://codeberg.org/10kx/lustx-patches) (Codeberg mirror of **Lustx Patches by sqzass**, GPLv3; upstream README lists `sqzass/lustx-patches`).

Lustx targets Discord, Telegram, Audiomack, SoundCloud, VPN/utility apps and a **Universal** patch group. Its app-specific patches do not apply to Snapchat; the Snapchat-applicable **Universal** patches were ported into ChapChap as **separate, opt-in selectable Morphe patches** (`default = false`) and registered as compatible with Snapchat `14.37.0.56` / `14.33.1.0`. No Lustx/Lustcord branding or product name is used; attribution and GPLv3 §7 notices are preserved in [`LUSTX_NOTICE.md`](LUSTX_NOTICE.md).

## Ported patches (10 patches, 18 options)

| Patch | Lustx source | Options | What it does on Snapchat |
| :--- | :--- | :--- | :--- |
| **Allow screenshots** | `all/screeny/AllowScreenshotsPatch.kt` | — | Clears `FLAG_SECURE` bits from every `Window.addFlags` / `Window.setFlags` literal in Snapchat DEX. Applied to 38 flag calls in 14.37.0.56. |
| **Allow screen recording** | `all/screeny/AllowScreenrecordingPatch.kt` | — | Clears `SurfaceView.setSecure(true)`; depends on **Allow screenshots**. Snapchat 14.37.0.56 uses `FLAG_SECURE` rather than `SurfaceView.setSecure`, so 0 `setSecure` call sites matched; selecting this patch still pulls in **Allow screenshots** and clears the secure window flag. |
| **Allow text selection** | `all/AllowTextSelectionPatch.kt` | — | Forces `setTextIsSelectable(true)` / `setLongClickable(true)` arguments true. Applied to 21 selection calls in Snapchat 14.37.0.56. |
| **Bypass screenshot detection** | `all/screeny/BypassScreenshotDetectionPatch.kt` | `blockContentObservers` (default true), `blockFileObservers` (default true) | Early-returns `ContentObserver.onChange` and `FileObserver.onEvent` callbacks; 7 observer methods matched in Snapchat 14.37.0.56. |
| **Force refresh rate** | `all/display/ForceRefreshRatePatch.kt` | `targetHz` (120/90/60, default 120), `patchSurface` (default true) | Rewrites existing `Surface.setFrameRate` requests (0 matched in Snapchat DEX) **and** writes `fr.josselinonduty.snapchat.opt.lustx_refresh_rate`; the extension reads that manifest option in `ModOverlay.applyWindowFlags` and sets `WindowManager.LayoutParams.preferredRefreshRate` on every Snapchat activity. Live log: `SnapTweaksRefresh: preferredRefreshRate=120`. |
| **Toast on launch** | `all/system/ToastOnLaunchPatch.kt` | `message` (free text, default `Patched build`), `longDuration` (default false) | Injects a `Toast.makeText(...).show()` at the start of `BaseApplication.onCreate` (Snapchat's `MushroomApplication` inherits `onCreate` from `com.snap.core.application.BaseApplication`). Verified with default `Patched build` and option `message=Hello Lustx`. |
| **Rename app label** | `all/apps/RenameAppPatch.kt` | `appLabel` (default `Current`) | Sets `android:label` on `<application>`, launcher activities and launcher aliases. Verified with `appLabel=SnapChap`: `aapt2 dump badging` reports `application-label:'SnapChap'` for base and all localized labels. |
| **Hide app icon** | `all/apps/HideAppIconPatch.kt` | — | Rewrites `android.intent.category.LAUNCHER` categories to `DEFAULT`. Snapchat 14.37.0.56 contains 308 launcher categories; verified 308 → 0 in the patched manifest (manifest-inspected only, not installed on the test device). |
| **Strip sensitive permissions** | `all/StripSensitivePermissionsPatch.kt` | 10 booleans: `location`, `contacts`, `smsCallLog`, `phone`, `cameraMic`, `storage`, `sensors`, `calendar`, `nearby`, `notifications` (Lustx defaults; cameraMic/storage/notifications off) | Removes matching `uses-permission` / `uses-permission-sdk-23` entries from the manifest. Verified against the default patched 14.37.0.56 manifest: permission entries 86 → 73, 13 entries removed across 12 unique names (`ACCESS_BACKGROUND_LOCATION`, `ACCESS_FINE_LOCATION`, `ACCESS_MEDIA_LOCATION`, `READ_CONTACTS` ×2, `WRITE_CONTACTS`, `GET_ACCOUNTS`, `READ_PHONE_STATE`, `READ_PHONE_NUMBERS`, `BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, `NEARBY_WIFI_DEVICES`, `HIGH_SAMPLING_RATE_SENSORS`). Manifest-inspected only, not installed on the test device. |
| **Spoof install source** | `all/apps/SpoofInstallSourcePatch.kt` | `installer` (Google Play default; Aurora, Galaxy Store, F-Droid, Amazon, AppGallery, GetApps, ADB) | Rewrites `PackageManager.getInstallerPackageName`, `InstallSourceInfo.getInstallingPackageName/getInitiatingPackageName/getOriginatingPackageName` to a constant string and `getPackageSource()` to `2`. Matched 7 getter calls in Snapchat 14.37.0.56. |

## Implementation files

- `patches/src/main/kotlin/fr/josselinonduty/snapchat/lustx/LustxScreenPatches.kt`
- `patches/src/main/kotlin/fr/josselinonduty/snapchat/lustx/LustxDisplaySystemPatches.kt`
- `patches/src/main/kotlin/fr/josselinonduty/snapchat/lustx/LustxManifestPatches.kt`
- `patches/src/main/kotlin/fr/josselinonduty/snapchat/lustx/LustxShared.kt`
- `extensions/snapchat/src/main/java/fr/josselinonduty/snapchat/ModOverlay.java` (reads `lustx_refresh_rate` manifest default and applies `preferredRefreshRate`)

Adaptations vs the upstream code:

- Package moved to `fr.josselinonduty.snapchat.lustx`; every patch is gated by `snapBytecodePatch` / `snapResourcePatch` (`compatibleWith(SNAPCHAT)` + `dependsOn(spoofSignaturePatch)`).
- **Toast on launch** walks Snapchat's `MushroomApplication` → `BaseApplication` chain instead of only direct `android.app.Application` subclasses; `message` is a free-text string option rather than a single fixed value.
- **Force refresh rate** also writes the manifest `opt.lustx_refresh_rate` default consumed by `ModOverlay.applyWindowFlags` (`window.getAttributes().preferredRefreshRate = hz`) so refreshing works even though Snapchat 14.37 does not call `Surface.setFrameRate` in DEX.
- `methodCall` based matchers from newer Lustx/patcher were replaced by direct instruction scans compatible with this repo's Morphe patcher `2.5.0`.
- **Allow screen recording** depends on **Allow screenshots** (same as upstream).

## Verification (bc7 build)

- Final signed bundle: `patches-1.0.0-dev.11.mpp` — 2,616,705 bytes — SHA-256 `c320c032d1abc870e4c9692a47558b4e4210eae78792c8cb3a98abe82b396c93` — `MorpheSig1` matches `morphe-signing.pub`.
- Default patched APK (`Snapchat-14.37.0.56-ChapChap-bc7.apk`): 61 applied, 0 failed (Lustx ports are opt-in, off by default). Hash in `TEST_REPORT.md`.
- Opt-in test APK (`lustx-bc7.apk`): 69 applied, 0 failed — all 8 runtime/testable Lustx ports enabled: Allow screenshots, Allow screen recording, Allow text selection, Bypass screenshot detection, Force refresh rate, Toast on launch, Rename app label, Spoof install source.
  - `ChapChapLustx: Allow screenshots processed 38 Window flag call(s)`
  - `ChapChapLustx: Allow screen recording processed 0 SurfaceView.setSecure call(s)`
  - `ChapChapLustx: Allow text selection processed 21 selection call(s)`
  - `ChapChapLustx: Bypass screenshot detection patched 7 observer method(s)`
  - `ChapChapLustx: Force refresh rate 120Hz rewrote 0 Surface.setFrameRate call(s); window preferredRefreshRate meta set`
  - `ChapChapLustx: Spoof install source com.android.vending patched 7 getter call(s)`
  - `ChapChapLustx: Toast on launch target=Lcom/snap/core/application/BaseApplication;`
  - Live device: launch toast captured (`Patched build`), custom option `message=Hello Lustx` captured on a second launch; `SnapTweaksRefresh: preferredRefreshRate=120` logged; chat list opened normally and screenshots captured successfully.
- Manifest test APK (`lustx-manifest.apk`): Rename app label + Hide app icon + Strip sensitive permissions = 64 applied, 0 failed; `aapt2` confirmed label `SnapChap`, LAUNCHER categories 308 → 0, 13 permission entries removed (not installed on device).
- Sources: Lustx Patches (Codeberg mirror `10kx/lustx-patches`, upstream by sqzass), GPLv3. Original notices copied in [`LUSTX_NOTICE.md`](LUSTX_NOTICE.md).

## Not ported

- Discord (232), Telegram (15), Audiomack, SoundCloud, MacroDroid, PortDroid, Proton VPN, ibis Paint X, Pawxy, Postparty, Ninja VPN, VPN Unlimited, SD Maid app-specific patches — target other apps.
- Universal patches requiring extra request/runtime extensions or unrelated to Snapchat: **Force offline** (ConnectivityManager/Wi-Fi spoof extension), **Remove PairIP**, **Bypass root/emulator detection**, **Spoof rooted environment**, **Force refresh rate's** no-call-site caveat handled by extension meta above, **Skip splash** and **Remove rate-us prompts** (Snapchat classes are obfuscated and these regex-name patches are unreliable), **Kill telemetry/crash SDKs** (Snapchat analytics is already covered by the existing `Block analytics uploads` / privacy hooks; the generic SDK method-name regex could hit non-SDK methods), **Disable boot start-up** (would remove ChapChap's own boot receiver for Auto Spotlight rescheduling), **Change version name/code** (version spoofing already handled; APK signing/install identity would be affected), **Change package name**, **Custom font**, **Change app icon** (Lustx Proton-only), **Toast** / **Universal cleanup** partial, **Strip VPN checks** (no Snapchat VPN gate verified).
- No Lustx code from Discord/Telegram extensions was included.
