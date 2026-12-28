# Projectivy Launcher

Package `com.spocky.projengmenu`, supported target `4.74` (versionCode `101`), as both the
publisher's GitHub universal APK
([spocky/miproja1](https://github.com/spocky/miproja1/releases), minSdk 23, all four ABIs) and
the APKMirror APKM (base + arm64-v8a/xhdpi splits, minSdk 29).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/projectivy/`](../../patches/src/main/kotlin/dev/hyzor/patches/projectivy/).

Both patches are on by default.

## Port notes

### Disable tracking

Ported from [hxreborn/revanced-patches](https://gitlab.com/hxreborn/revanced-patches)
(GPL-3.0-only, commit `ea27afb2`) through
[nl-morphe-patches](https://gitlab.com/johninnld/nl-morphe-patches), which targets 4.73.

| Hook | 4.74 target (APK / APKM) | Effect |
|---|---|---|
| Analytics helper | `PTUtils.e(String, String, String)V` (`item_category`) | returns before the `Bundle` and `FirebaseAnalytics.logEvent` |
| Firebase Performance | `sh1.a(Z)V` / `ph1.a(Z)V` (`Firebase Performance is Enabled`) | returns before the Remote Config value is applied |
| Advertising ID | `w7.c()V` (`com.google.android.gms.ads.identifier.service.START`) | returns before binding to the Play services advertising-ID service |
| Firebase Installations | `hh1.a(String)URL` / `eh1.a(String)URL` (the installations URL) | the host literal becomes `localhost`, so the URL cannot be built |
| Crashlytics settings | `aw3.a()URL` / `rv3.a()URL` (`firebase-settings.crashlytics.com`) | the `Uri.Builder` authority becomes `localhost` |

Each fingerprint is structural — a return type plus string literals — and the patch resolves
each with `matchAll()` and requires exactly one match, so a build that moves a literal fails the
patch instead of silently rewriting the wrong method. The `URL` return type is what excludes
the second Crashlytics literal: it lives in a coroutine body returning `Object`.

This is **not** a firewall. `FirebaseInitProvider`, Firebase's own plumbing, Crashlytics' initialisation
and Analytics' automatic session events are left alone. The guarantee is the app's own event calls and the
two named endpoint builders. On a fresh 4.74 install the app's privacy preference is off anyway (`logcat`
shows `FA: App measurement disabled by setAnalyticsCollectionEnabled(false)`).

### Unlock Premium

Ported from the 4.71 "Unlock Premium" patch in
[Entree3k/Morning-Entree-Patches](https://github.com/Entree3k/Morning-Entree-Patches)
(GPLv3). The design has not changed; the R8 names differ even between the two 4.74 containers, so the
fingerprints anchor on structure:

| Role | 4.74 APK | 4.74 APKM |
|---|---|---|
| premium state | `ke4.d(Boolean.TRUE)` | `zd4.d(Boolean.TRUE)` |
| read-only view | `ty4.b(...)` | `hy4.b(...)` |
| license writer | `d(boolean)` (reads `dm3.l`, writes `di4.h`) | `d(boolean)` (reads `ul3.l`, writes `sh4.h`) |

Both containers are declared because `ApkFileType` is part of compatibility.

## Install compatibility

The GitHub APK is universal, so the patched file installs on 64-bit and 32-bit TVs. The APKMirror APKM is
the arm64-v8a + xhdpi variant; a 32-bit TV rejects its output with `INSTALL_FAILED_NO_MATCHING_ABIS`.

The app ships `android:extractNativeLibs="false"` and keeps its libraries uncompressed. Morphe
repackages the APK, and on Android 15/16 devices with **16 KB memory pages** the repackaged
file can be rejected with:

```text
INSTALL_FAILED_NO_MATCHING_ABIS: Failed to extract native libraries, res=-113
```

Every Projectivy patch therefore depends on an internal resource patch
([ExtractNativeLibsPatch.kt](../../patches/src/main/kotlin/dev/hyzor/patches/projectivy/install/ExtractNativeLibsPatch.kt))
that sets `android:extractNativeLibs="true"`. The installer then extracts the libraries to the
app's native library directory at install time, where the zip layout no longer matters. It is
harmless on 4 KB devices and adds about 1 MB of extracted libraries.

## How the app decides you are premium

`PTApplication` creates one `MutableStateFlow<Boolean>` in its constructor and publishes it
through `asStateFlow()`. Every premium screen reads that wrapper; roughly thirty classes use
it directly, including the settings pages, display profiles, custom background, theme import
and parental control.

The flag is inverted from what the name suggests: **`true` means not registered.**
`pj3` (the Premium page) shows the register text and the purchase animation while it is
`true`, and `ToggleParentalControlActivity` sends the user to `PremiumActivity` when it is
`true` and an action is already in use. Setting it to `false` is the app's own "registered"
state.

After construction the only writer is `PTApplication.d(Z)V`:

```java
void d(boolean needsLock) {
    boolean locked = needsLock &&
        (lastStart <= 0 || System.currentTimeMillis() - lastStart > 8 days);
    premiumFlow.setValue(locked);
}
```

`d` is called with `!purchased` from the Play Billing collector, and with `true` from the
startup path. The timestamp is a `dm3.l` preference, so the expression is an eight-day
re-check window (`0x2932e000` ms = 691,200,000 ms). On a re-signed build the purchase check
always fails, so `d` would put the flow back to `true` shortly after startup.

The patch therefore does two things:

1. the constructor's `Boolean.TRUE` seed becomes `Boolean.FALSE`;
2. `d(Z)V` starts with `return-void`, so nothing can flip the flow back.

There is no second copy of the decision — the mutable flow is written only by the constructor
and `d`, and every consumer reads the same wrapper.

`PTApplication.f()`, the native `PTUtils` signature check, is left alone. It is consulted on
startup to choose a fallback device id for analytics; it does not gate premium. Only
client-side decisions change: anything Projectivy's backend or Play Billing reports is
untouched.

## Performance after patching

Report (2026-11-30, Shield TV `mdarcy`, Android 11, 4.74): returning to the home screen from SmartTube, or
leaving the home screen's About card, freezes for a second or two.

**The patch does not cause it; the launcher's own media-session handling does.** `NotificationListener`
collects the active media sessions on the main dispatcher, and media3's conversion of a legacy session
queue (`MCImplLegacy: Adding a fake MediaItem at the end of the list…`) blocks the UI thread. A paused
session is enough. None of the patch's hooks is in that path, and the media integration is not
premium-gated. Measured on the device with `dumpsys gfxinfo` and `logcat`:

| Scenario | `Choreographer` skips | Media-controller log lines |
|---|---|---|
| SmartTube playback → Home | 87, 82, 167 frames (~1.4 s, 1.4 s, 2.8 s) | 19 |
| Android Settings → Home | none | 0 |
| About card → Back | 84 frames (~1.4 s) | 2 |
| either one, notification access revoked | none | 0 |

- **Workarounds:** stop the media app before pressing Home, or revoke Projectivy's notification access,
  which costs notifications and Now Playing. Hiding the Now Playing row does not help, because the scan
  runs from the listener, not from the row.
- **A possible patch (not implemented):** all session access funnels through `NotificationListener.e()`,
  the only caller of `MediaSessionManager.getActiveSessions`. Making it a no-op would keep the notification
  icon and panel, and lose Now Playing and the "ignore idle mode during media playback" setting. Keeping
  its `sk.d()` audio callbacks would save that setting. Moving the work off the main thread is the better
  fix, but not realistic in bytecode.
- The bug has not been reported to the developer (the reporter's choice as of 2026-11-30).

## First-run onboarding

Both builds cold-start into `OnboardingActivity` with no fatal exception (recorded for the APK
and the arm64 APKM outputs). The Premium checks do not need the onboarding to be completed: the
premium-only editors are opened directly by intent, e.g.

```bash
adb shell am start -a android.intent.action.VIEW \
  -d file:///sdcard/Download/ptest.pltheme -t application/octet-stream
```

The first page is **Welcome!**, with the focus on **Next**.

FILL: the later pages (and whether they need a launcher-default or usage-access grant) were not recorded
on 4.74.

## Verification

Both stock containers apply with `--validate` (Morphe 2.3.0), 6 classes mutable with both patches. Every
hook, `extractNativeLibs="true"` and the preserved libraries were read back from both outputs.

On an emulator (Android 16, 4 KB pages) both outputs install, the APK as `x86_64` and the APKM as
`arm64-v8a`, and cold-start into `OnboardingActivity` with no fatal exception. Premium A/B with the app's
own gated entry point, repeated after 15 seconds so the startup re-check and billing collector had run:

```text
adb shell am start -a android.intent.action.VIEW \
  -d file:///sdcard/Download/ptest.pltheme -t application/octet-stream \
  -n com.spocky.projengmenu/.ui.launcherActivities.ImportThemeActivity
```

| Build | Result |
|---|---|
| stock 4.74 APK | `PremiumActivity` becomes the top activity |
| patched APK and patched APKM | `ImportThemeActivity` starts and finishes; `PremiumActivity` is never started |

`tools/device_test.py` repeats that check on the TV emulator (Android 16, 2026-12-27, GitHub APK), each time from a
clean install: the patched build passes, and the unpatched app fails because it opens **Premium only!**. The patched
app shows no page of its own for the invalid file, so the flow also requires Android to report that
`ImportThemeActivity` was started.

On the reporter's Shield TV (Android 11, 2026-11-30), a both-patches 4.74 build runs with the premium gate
open; see [Performance after patching](#performance-after-patching).

Not exercised: a 16 KB-page device, a real purchase, a real theme/background import (the probe file is
deliberately invalid), the 8-day re-check window, and a 32-bit-only APKM. Tracking suppression is verified
statically and by the app starting normally, not by a network capture.
