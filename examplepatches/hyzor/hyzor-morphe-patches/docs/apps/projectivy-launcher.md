# Projectivy Launcher

Package `com.spocky.projengmenu`, supported target `4.74` (versionCode `101`), as both the
publisher's GitHub universal APK
([spocky/miproja1](https://github.com/spocky/miproja1/releases), minSdk 23, all four ABIs) and
the APKMirror APKM (base + arm64-v8a/xhdpi splits, minSdk 29).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/projectivy/`](../../patches/src/main/kotlin/dev/hyzor/patches/projectivy/).

| Patch | Default | What it does |
|---|---|---|
| Unlock Premium | on | Starts the app in its registered state, so the premium purchase prompts and feature locks are gone. |
| Disable tracking | on | Stops the app's analytics events, Firebase Performance configuration, advertising-ID lookup and the Firebase Installations and Crashlytics settings requests. |

## Port notes

### Disable tracking

Ported from [hxreborn/revanced-patches](https://gitlab.com/hxreborn/revanced-patches)
(GPL-3.0-only, commit `ea27afb2`) through
[nl-morphe-patches](https://gitlab.com/johninnld/nl-morphe-patches), which had it resolved for
4.73. The five hooks are unchanged; only the 4.74 obfuscation names moved.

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

This is **not** a firewall and does not make the app offline. `FirebaseInitProvider` still
initialises `FirebaseApp`, Firebase's own plumbing still runs, and Firebase Analytics'
automatic session events plus the measurement flag `PTApplication.e()` propagates from the
app's own privacy preference are left alone. On a fresh 4.74 install that preference is off
anyway — `logcat` shows `FA: App measurement disabled by setAnalyticsCollectionEnabled(false)`
— but the patch's guarantee is the app's own event calls and the two named endpoint builders,
not global network silence. Crashlytics still initialises (its report-upload endpoint is not
rewritten); the patch stops the settings fetch that precedes it.

### Unlock Premium

Ported from the 4.71 "Unlock Premium" patch in
[Entree3k/Morning-Entree-Patches](https://github.com/Entree3k/Morning-Entree-Patches)
(GPLv3). The 4.74 build keeps the same design — one `StateFlow<Boolean>` created by
`PTApplication` and one writer that re-checks the license — through re-obfuscated helpers:

| Role | 4.71 (upstream) | 4.73 | 4.74 APK | 4.74 APKM |
|---|---|---|---|---|
| premium state | `PTApplication` field seeded in `<init>` | `os1.a(Boolean.TRUE)` | `ke4.d(Boolean.TRUE)` | `zd4.d(Boolean.TRUE)` |
| read-only view | — | `mv4.c(...)` | `ty4.b(...)` | `hy4.b(...)` |
| license writer | static `a(PTApplication, boolean)` | instance `d(boolean)` | `d(boolean)` (reads `dm3.l`, writes `di4.h`) | `d(boolean)` (reads `ul3.l`, writes `sh4.h`) |

The ported 4.73 and 4.74 builds do not share R8 names (4.73 is retained only as a rollback
backup once 4.74 landed), which is why the fingerprints avoid obfuscated class names and anchor
on structure. Both 4.74 containers are declared — the GitHub APK and the APKMirror APKM —
because `ApkFileType` is part of compatibility.

## Install compatibility

The GitHub 4.74 APK is universal with all four ABIs (`arm64-v8a`, `armeabi-v7a`, `x86`,
`x86_64`), so the same patched file installs on 64-bit and 32-bit TVs. The APKMirror 4.74 APKM
is the arm64-v8a + xhdpi variant (base APK plus splits); its patched output carries only
`arm64-v8a` libraries, so it is the right choice for a 64-bit TV and is rejected by a 32-bit
one with `INSTALL_FAILED_NO_MATCHING_ABIS`.

It ships `android:extractNativeLibs="false"` and keeps its libraries uncompressed. Morphe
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

An APKM carries only its own ABIs: the arm64-only bundle produces an arm64-only APK, which
fails on a 32-bit TV. That is the bundle's property, not something the manifest hook can fix.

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

## Verification

Static:

- `tools/verify_fingerprints.py` resolves both premium anchors and all five tracking string
  anchors on the stock 4.74 APK **and** on the stock 4.74 APKM (through its `base.apk`).
- Morphe 2.3.0 applies the bundle with `--validate` to both stock inputs:
  - on the APK, `Disable tracking` alone changes 5 of 7,671 classes (`PTUtils`, `sh1`, `w7`,
    `hh1`, `aw3`) and the two patches together change 6 (the five plus `PTApplication`);
  - on the APKM, the two patches together change 6 of 7,660 classes (`PTUtils`, `ph1`, `w7`,
    `eh1`, `rv3`, `PTApplication`), and Morphe merges the splits into one APK;
  - the modified classes are stripped from their original DEX and emitted in a new
    `classes4.dex`, and both outputs are signed with the project key
    (`07c15a63…`) and still declare `com.spocky.projengmenu` `4.74` (`101`).
- The patched DEX was decoded and checked for both builds:
  - `PTApplication.<init>` loads `Ljava/lang/Boolean;->FALSE` where the stock build loads
    `TRUE`;
  - `PTApplication.d(Z)V` is `return-void` at offset 0 (the old body is dead code);
  - `PTUtils.e`, `sh1.a(Z)` / `ph1.a(Z)` and `w7.c()` are each `return-void` at offset 0;
  - `hh1.a(String)URL` / `eh1.a(String)URL` build from `const-string "localhost"`, and
    `aw3.a()URL` / `rv3.a()URL` pass `"localhost"` as the authority, so their existing
    error/connection-failure paths run.
- The manifest hook sets `android:extractNativeLibs="true"`; `dumpsys package` on both
  installed builds reports `extractNativeLibs=true`, and the input native libraries are
  preserved (four ABIs in the APK, `arm64-v8a` in the APKM).

Device (emulator `emulator-5554`, `sdk_gphone64_x86_64`, Android 16 / API 36, 4 KB pages,
ABI list `x86_64,arm64-v8a`):

- The patched APK installs with `primaryCpuAbi=x86_64`, the patched APKM output installs with
  `primaryCpuAbi=arm64-v8a`, and both cold-start into `OnboardingActivity` with no
  `FATAL EXCEPTION` in `logcat`.
- Premium gate A/B with the app's own gated entry point, `ImportThemeActivity`:

```text
adb shell am start -a android.intent.action.VIEW \
  -d file:///sdcard/Download/ptest.pltheme -t application/octet-stream \
  -n com.spocky.projengmenu/.ui.launcherActivities.ImportThemeActivity
```

| Build | Result |
|---|---|
| stock 4.74 APK | `PremiumActivity` becomes the top activity |
| 4.74 APK + both patches | `ImportThemeActivity` starts and finishes; `PremiumActivity` is never started |
| 4.74 APKM + both patches | same: the import activity starts and finishes, no `PremiumActivity` |

- The probes were repeated after a 15-second wait, so the startup re-check and the billing
  collector had run.
- `logcat` on the patched builds shows Firebase Analytics measurement disabled (the APK build
  through `setAnalyticsCollectionEnabled(false)`, the APKM build through the manifest) and the
  Crashlytics initialisation that the tracking patch deliberately leaves in place.

Not exercised: the launcher on an Android TV image or a 16 KB-page device (the attached
emulator is a phone image with 4 KB pages), a real purchase, a real theme/background import
(the probe file is deliberately invalid, so the import path errors after the gate), the 8-day
re-check window, a 32-bit-only APKM variant (only the arm64-v8a bundle was supplied), and any
network capture of the suppressed endpoints. Tracking suppression is therefore verified
statically (fingerprints plus emitted bytecode) and by the app starting normally with the
hooks in place; it is not a measured absence of traffic.
