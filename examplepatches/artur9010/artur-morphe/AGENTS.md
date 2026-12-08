# AGENTS.md — artur-morphe

Notes for anyone (human or agent) working on these Morphe patches.

> **Keep this file up to date.** Any change that affects the build, release process, patch
> targets, conventions, or the non-obvious Glovo behaviour described here must update this file in
> the same change. Stale notes are worse than no notes.

> **Never commit or push without the user's explicit approval.** Make the change, build/test it,
> then stop and wait for an explicit "commit" / "push" instruction. This applies to every change,
> including documentation and AGENTS.md itself.

## 1. What this repo is

Morphe patches for the apps I use:

- **Glovo** (`com.glovo`), written against **Glovo 2026.49.0**, version code **430120**,
  distributed as an **XAPK** on APKPure.
- **Anker Make / eufyMake** (`com.oceanwing.FDMPrint`), written against **v5.1.0_9454**,
  version code **9454**, distributed as an **XAPK** on APKPure.

The repository contains source code only. Never commit APKs, XAPKs, signing keys, keystores, API
keys or other secrets.

## 2. Layout

```
patches/src/main/kotlin/app/artur9010/patches/
  shared/Constants.kt                 # Compatibility + app targets
  glovo/ads/HideAdsPatch.kt
  glovo/maps/MicroGMapsPatch.kt
  glovo/theme/DarkModePatch.kt
  glovo/telemetry/DisableTelemetryPatch.kt
  eufymake/popups/DisablePromoPopupsPatch.kt
  eufymake/telemetry/DisableTelemetryPatch.kt
  eufymake/files/RemoveFileAssociationsPatch.kt
  eufymake/shared/DartSnapshot.kt      # byte patching libapp.so string literals
extensions/extension/src/main/java/app/artur9010/extension/glovo/MicroGMaps.java
extensions/extension/src/main/java/app/artur9010/extension/glovo/DarkColors.java
patches/build.gradle.kts               # also builds the extension dex (see below)
settings.gradle.kts                    # plugin + repositories
local.properties                       # not committed; sdk.dir only
```

## 3. Build

### Requirements

- JDK 17+ (the build runs on JDK 25 here).
- Android SDK with **platform 36** installed, for `android.jar` used by the extension.
- A GitHub PAT with `read:packages` for the Morphe Gradle plugin / patcher, unless the artifacts
  are already in `~/.m2` (see below).

`~/.gradle/gradle.properties` (never commit):

```properties
gpr.user=<github-user>
gpr.key=<token-with-read:packages>
```

`local.properties` (gitignored):

```properties
sdk.dir=/home/artur9010/Android/Sdk
```

### Commands

```sh
./gradlew buildAndroid
# local bundle: patches/build/libs/patches-<version>.mpp

./gradlew check
./gradlew generatePatchesList
```

Use `-Pversion=x.y.z` to produce a distinguishable local bundle without changing
`gradle.properties`:

```sh
./gradlew buildAndroid -Pversion=1.3.1
```

`settings.gradle.kts` has `mavenLocal()` first, so locally published patcher/plugin artifacts can
be used offline. The plugin is `app.morphe.patches` **2.1.2**; the patcher catalog entry is
**2.8.2**.

### The extension is not an AGP module

`extensions/extension` intentionally has **no** `build.gradle.kts`. The template's Android
extension module cannot build here because its downloaded `aapt2` is a generic Linux binary that
does not run on NixOS without `nix-ld`.

Instead, `patches/build.gradle.kts`:

1. compiles `extensions/extension/src/main/java/**` with `javac` against
   `$sdk.dir/platforms/android-36/android.jar`;
2. runs D8 (already on the build classpath) with min API 23;
3. writes `build/extension/dex/extensions/extension.mpe`;
4. adds that directory to the `main` resources and makes `processResources` and **`sourcesJar`**
   depend on the dex task.

If you add another extension class, keep it under that source tree; no extra Gradle module is
needed. If you change the generated resource path, `extendWith("extensions/extension.mpe")` must
match it.

## 4. Patch conventions

- **Pin compatibility.** Every patch declares `compatibleWith(COMPATIBILITY_GLOVO)`. The target is
  pinned by version **and** version code because Glovo's classes are R8-obfuscated and change on
  every release.
- **Fail loudly.** When a required class/method is missing, throw `PatchException` naming the exact
  target and say the app version is probably unsupported. Do not silently skip a required hook.
- **Optional third-party SDKs may be skipped.** The telemetry patch intentionally stubs only
  classes/methods that exist (`mutableClassDefByOrNull`), because SDKs come and go between
  releases. App-specific code must stay strict.
- **Use choke points.** Prefer one early dispatcher/entry point over editing every caller. The ads
  and maps patches rely on dispatchers whose callers already accept `null`/no-op.
- **Internal helpers are nameless patches.** A `patch { ... }` with no name is not listed in Morphe
  Manager but still runs as a dependency.
- **User-facing patches default on** unless they need user input (e.g. an API key) or are
  experimental. Dark mode is `default = false`: it approximates a theme Glovo does not ship.
- **Dart literals are patched in place, same length only.** Anker Make is Flutter, so its patches
  edit UTF-8 string literals in `libapp.so` through `DartSnapshot.replaceLiterals`, which refuses
  a replacement of a different byte length and refuses a literal that does not occur exactly once.
  Never relax either check: a shorter or longer replacement corrupts the snapshot layout.

### README / release files

- Do not edit between `<!-- PATCHES_START -->` and `<!-- PATCHES_END -->`; it is generated by
  semantic-release.
- Do not manually edit `patches-list.json` or `patches-bundle.json`.
- `README.md` prose outside the markers is maintained by hand; keep it accurate when patches are
  added or removed.

## 5. Glovo reverse-engineering notes

### Ads (BDUI)

Glovo's feed is backend-driven UI. Ads are not Google Mobile Ads; the backend sends typed `ADS_*`
components, deserialized into app classes and resolved to renderers through:

```
Lnv9;->a(Lek6;)Lmi6;     # component dispatcher; returns null for unknown components
Laf;->a(Lec;Lnv9;)Lya;   # action dispatcher; returns null for unknown actions
```

The patch prepends `instance-of` guards for the ad component classes and returns `null`. Callers
already treat `null` as "render nothing".

The sticky ad bar is the `SHOW_ADS_STICKY_BAR` action (`Lvrt;`). The ongoing-order ad fragment is
inserted by:

```
Lbj30;->f(Landroidx/fragment/app/b0;Lrzy;Lcul;J)V
```

Early-returning from it is safe; the `ads_fragment_container` is `wrap_content` and collapses.

Do not try to hide ads by removing views: the ad components never get a renderer.

### Maps / MicroG-RE

The map is black in any re-signed build because Glovo's Google Maps API key is bound to Glovo's
release signing certificate. The patch uses MicroG-RE instead of a custom API key.

Required on the device: **MicroG-RE 7.0.0+** (`app.revanced.android.gms`). Do **not** also apply
Riko's `MicroG-RE maps support` patch: it injects into the same loader and conflicts.

Key targets:

```
Lms30;->b(Landroid/content/Context;Laoh;)Landroid/content/Context;
```

This is the Maps Dynamite module loader. The extension returns MicroG-RE's context from it.

MicroG-RE's `CreatorImpl` picks its renderer from `pref_map_engine` **of the process it runs in**.
When loaded into Glovo it reads Glovo's preferences, so MicroG's own renderer setting has no
effect. The extension writes `pref_map_engine=mapbox` into the host app's default preferences.

Mapbox (MapLibre) uses the live OpenFreeMap `liberty` style. Glovo's custom style and map-type
calls crash MicroG's Mapbox renderer:

```
GoogleMapImpl.setMapStyle / setMapType
  -> applyMapStyle -> reorderTileOverlays
  -> getAnnotationLayerId -> AnnotationManager.getLayerId  (native SIGSEGV)
```

The patch stubs the client calls:

- `Lrrc;->j(Lhlh;)V` — `GoogleMap.setMapStyle`
- `Lfmh;->invoke(...)` — the `setMapType` branch (transaction sent directly from the callback)

**Do not switch to VTM.** MicroG-RE's VTM renderer loads, but its hardcoded tile server
`http://opensciencemap.org/tiles/vtm` is a parked domain that returns an HTML redirect, so the map
stays grey. Mapbox with `setMapStyle`/`setMapType` stubbed is the working configuration.

### Telemetry

The telemetry patch combines manifest collection flags with SDK stubs:

- Firebase Analytics / Crashlytics / Performance / Sessions: manifest flags
- Google Analytics: `AppMeasurement.logEventInternal` stub
- Adjust: `initSdk` + tracking/attribution/session methods
- Perseus (Delivery Hero): `execute` + session tracking
- Datadog RUM: remove the auto-init `com.datadog.android.rum.DdRumContentProvider` provider
- Firebase collection toggles: `FirebaseAnalytics.b(Z)` and `FirebaseCrashlytics.a(Z)` stubs

Kept working on purpose:

- Firebase Messaging / FCM
- Braze push delivery and notification handling (the main Braze analytics class is not present in
  the dex; only push/UI receivers are)
- Facebook/Meta app-events classes are not present

**Residential proxies:** no residential-proxy SDK exists in 2026.49.0. The `proxy` strings in the
APK are 3-D Secure payment proxies, Android `ImageProxy`/camera proxies, and generic HTTP proxy
handling. Do not invent a "residential proxy" blocker.

### Dark mode

Glovo ships **no dark theme**. The build only carries the scaffolding for one, all of it dead:

- feature flag `BDUI_DARK_THEME_ENABLED` (`Lr6r;->a`, default `FALSE`, resolved by `Lmx50;->c`),
- unused `appearance_management_*` string IDs (no values in `resources.arsc`, no code references),
- BDUI DTOs with light/dark pairs (`Color(lightColorHex/​darkColorHex)`, `Image(lightImageId/​darkImageId)`,
  `darkImageUrl`, `darkAnimationUrl`) — the dark field is never read. `Luvx;` carries
  `ComposeColor(lightValue, darkValue)` and only `.a` is ever used.

So dark mode is generated by the patch, not switched on. The patch is **experimental and off by
default**: it approximates a dark theme rather than switching to one. It is a set of hooks, in this
order:

1. **Design-system tokens.** ~600 `long getX()` getters reachable through `Lur7;->a`. In 2026.49.0:
   `Lx97;` (485 real tokens plus 124 `throw` stubs), `Lds7;` (`CUSTOMER`) and `Lvid;` (Prime).
   The themes read `Lx97` **fields** directly instead of calling its getters, so all three are
   wrapped. Found by shape (≥300 parameterless `long` getters), never by name; only plain field-read
   getters are wrapped so nothing is transformed twice. 1703 getters in total.
2. **Material colour scheme.** Glovo builds a `ColorScheme` from a static palette (`Luc6;`, 47 longs
   copied 1:1 from `Ls1l;`). It is the only class with ≥30 static `long` fields, no instance `long`
   field, and a `<clinit>` that does nothing but copy (`sget-wide`/`sput-wide`). All 47 values are
   transformed. `MaterialTheme` takes `LocalContentColor` from it.
3. **Compose neutral constants.** `Color.Black` and `Color.White` are used directly by code that
   bypasses the design system. `Color.Black` is the default `LocalContentColor` (profile header,
   checkout titles) and `Color.White` is used for surfaces (settings toolbar, back-button circles).
   Both assignments in the Compose `Color` value class `<clinit>` are transformed
   (`#000000 → #F2F2F3`, `#FFFFFF → #121212`). Runtime copies such as `Color.Black.copy(alpha = …)`
   are new values and unaffected.
4. **Backend colours.** BDUI payload colours are parsed from hex in exactly one method; it is found
   by shape (static `String -> colour object` that calls `Color.parseColor` and wraps the result in
   the type it returns) and the parsed colour is transformed.
5. **Resources.** `colors.xml` semantic palette (`globalBackground` and friends, `primaryText`,
   `secondaryText`, `primaryIcon/Border`, disabled), the `bg_rounded_corners_top` shape and the
   `home_curve` vector (both were white), and the two layouts that hardcode
   `android:background="@color/primitive_white"` (`profile_fragment_content.xml`,
   `fragment_popup_dialog.xml`).

**Theme gotcha.** `Theme.Customer` is declared **twice**, in `res/values/styles.xml` and completely
again in `res/values-v29/styles.xml`. Resource variants replace each other, they do not merge, so
anything added only to `values/` is ignored on Android 10+. The patch writes to both files and hits
`Theme.Base`, `Theme.Customer`, `Theme.Customer.TransparentStatusBar` and `PopupTheme`:
`windowBackground`, `windowLightStatusBar/NavigationBar = false` (plus a sweep of every style that
sets them to `true`), `textColorPrimary/Secondary/Hint`, `colorBackground`, `colorSurface*`,
`colorOutline*`, `colorControlNormal`.

**Transform** (`DarkColors.of(long)`): sRGB colours are packed as `ARGB << 32` (low word is the colour
space id, 0; a non-zero low word means wide-gamut and is left alone). Opaque neutrals have their
lightness inverted across a compressed ramp (`#FFFFFFFF → #FF121212`, `#FF000000 → #FFF2F2F3`).
Chromatic colours keep hue and chroma and are lifted to `L ≥ 0.52`; light chromatic tints
(`L ≥ 0.78`, e.g. the yellow page background) are flattened to a near-black with 15% of the chroma,
otherwise a yellow card stays bright while its text turns light. Translucent tokens are left
untouched: white dividers and black shadows are already correct on a dark surface.

**Known limits:**

- **The map stays light.** MicroG-RE applies Glovo's style operations to its bundled OpenFreeMap
  style, and letting `setMapStyle` through crashes the Mapbox renderer. A `invert_lightness` style
  was tried and crashed the app on a map screen; the maps patch keeps stubbing `setMapStyle`.
  MicroG-RE has no dark-style preference of its own.
- **Brand headers that are images** (the Discover header illustration) stay yellow, while the title
  on top is a token and turns light. Colours inside BDUI payloads are handled (hook 4); images are
  not.
- A few on-brand icon tokens resolve to `#121212` on dark surfaces and disappear; they only need
  fixing if they show up on a plain surface.

## 6. Anker Make (eufyMake) reverse-engineering notes

Package `com.oceanwing.FDMPrint`, version `v5.1.0_9454`, version code `9454`. The XAPK contains the
base APK, 13 locale splits, an 178 MB `models` split (AI/print assets) and `config.arm64_v8a`
(117 MB, all native libraries). Only **arm64-v8a** ships, so `libapp.so` exists at
`lib/arm64-v8a/libapp.so` in the merged APK.

### The app is Flutter, and the DEX is packed

`classes.dex` in the base APK holds **60 classes**: an Ijiami (爱加密) shell plus R classes. The
manifest declares `android:name="s.h.e.l.l.S"` and `android:componentFactory="s.h.e.l.l.A"`, and the
APK ships `assets/ijiami.dat`, `assets/ijiami.ajm`, `assets/ijm_lib/**/libexec.so`,
`libijmdetect-drisk.so` and `com.ijm.detect.drisk.*` components. The real Java (Firebase, ML Kit,
Stripe, SensorsData, the Flutter embedding) is decrypted from `ijiami.dat` at runtime.

**Consequences:** there is nothing meaningful to patch in smali. Do not add `classDef`-based
patches for this app; they either fail or patch the shell. Undoing the packer is a separate
research project, not a patch.

### Everything else is Dart AOT

`libapp.so` (36 MB) is a non-obfuscated Dart snapshot: class names, Dart file paths and string
literals are all readable. That is what the patches use:

- `DartSnapshot.replaceLiterals` rewrites a literal in place. The replacement **must be the same
  byte length** and the original **must occur exactly once**; otherwise the patch throws. That is
  the only integrity check available, so keep it.
- The manifest is plain and can be edited normally (that is how the Firebase flags and the
  `ReceiveFileActivity` intent filters are handled).

### Promotional popups

The fullscreen CMS popups are fetched from `app/news/get_popups`; clicking one is reported to
`app/news/popup_record`. Related snapshot strings: `filterValidPopups`, `fetchPopups`,
`_dismissAllPopups`, `_handlePopup`, `popup_id`/`popup_type`/`popup_name`, `trackClickPopupBuy`,
`UVFirstPrintFloatingPopup`.

The patch rewrites the fetch path to `app/news/off_popups` (same length), so the request 404s and
nothing is rendered. It does not touch `app/news/popup_record`, the news center, firmware notices
or the rest of the CMS (`/web/cms-proxy/common/content`, `MainCMSBanner`).

If a build starts showing popups again while this patch applies cleanly, suspect a local cache of
previously fetched popups before assuming the endpoint moved.

### Telemetry

The main tracker is **ShenCe / SensorsData**, driven from Dart through
`sensors_analytics_flutter_plugin` (`fdm_base/data_center/sensors_analytics_manager.dart`) and
backed by the Java SDK, whose auto-init provider is
`com.sensorsdata.analytics.android.sdk.data.SensorsDataContentProvider`.

The ingestion hosts are literals in the snapshot:

```
https://dts-log.anker.com/sa?project={default,production}
https://dts-log-eu.anker.com/sa?project={default,production}
```

Each occurs exactly once. The patch rewrites `anker.com` to `anker.inv`, which does not resolve,
so the SDK initialises but never uploads. Firebase Analytics/Crashlytics/Performance/Sessions are
already declared off except `firebase_performance_*`, which the patch flips; **do not remove
`FirebaseInitProvider`** or FCM push stops working. Log uploads to Anker support are left alone.

### File handler registration

`ReceiveFileActivity` declares two `VIEW` intent filters (`file` and `content` schemes). Their
`<data>` elements are separate, so the wildcard `mimeType="*/*"` entry alone makes the app a
candidate for almost every file the system can open. The patch removes those `VIEW` filters
entirely; the OAuth `AlexaLinkActivity` https filter and the launcher stay.

### Verification status

The patches are verified statically: merge the XAPK with `ApkMerger`, run the patches, then check
that `libapp.so` holds the new literals (and none of the old ones) and that the patched manifest has
the filters and provider removed. They have **not** been confirmed on a device. Re-signing an
Ijiami-protected build may itself trip the packer's integrity checks; if the app refuses to start
after patching, that is the first thing to investigate.

## 7. Testing workflow

There is no committed instrumentation. The local verification harness (when present) does:

1. merge the Glovo XAPK into a single APK with `app.morphe.patcher.apk.ApkMerger`;
2. load the produced `.mpp` with `loadPatchesFromJar` and run `Patcher`;
3. disassemble the patched dex and assert the injected instructions;
4. decode the patched manifest and assert metadata/provider changes.

For Anker Make the same harness is enough up to step 2, but there is no dex to disassemble; assert
on the patched archive instead:

- `lib/arm64-v8a/libapp.so` contains the new literals (`app/news/off_popups`,
  `dts-log.anker.inv`) and none of the old ones, and its size is unchanged;
- the patched manifest no longer has the `ReceiveFileActivity` `VIEW` filters or the SensorsData
  provider, and still has the launcher, the `AlexaLinkActivity` https filter and
  `FirebaseInitProvider`.

A cheap way to do that without a harness: merge and patch, then open the output with a zip reader
and grep `libapp.so`; decode the manifest with any AXML parser (jadx refuses this APK because the
embedded `res_editor_v1.zip` is mistaken for a Java archive, so extract `classes.dex` first or use
a standalone parser).

A quick manual check of the installed APK:

```sh
adb pull "$(adb shell pm path com.glovo | sed 's/package://' | tr -d '\r')" /tmp/glovo.apk
jadx --no-src -d /tmp/glovo-res /tmp/glovo.apk
# inspect /tmp/glovo-res/resources/AndroidManifest.xml
```

On-device testing:

```sh
adb push patches/build/libs/patches-<v>.mpp /sdcard/Download/
# import the file in Morphe Manager, apply all patches, install over the existing app
```

**The device and its adb.** The test device is a Pixel 9 (`tokay`) reachable over paired wireless
ADB at **`192.168.1.177:39929`** (the port changes when the pairing is renewed, so re-check it if
`connect` fails):

```sh
ADB=/nix/store/4xbrjr4gck1i44cfsa7s5l8v16crwpp0-android-tools-37.0.0p1/bin/adb
$ADB connect 192.168.1.177:39929
$ADB devices -l
$ADB push patches/build/libs/patches-<v>.mpp /sdcard/Download/
$ADB shell sha256sum /sdcard/Download/patches-<v>.mpp   # compare with the local file
```

`~/Android/Sdk/platform-tools/adb` is a generic Linux binary and does **not** run on NixOS
(`Could not start dynamically linked executable ... stub-ld`). Use the Nix-provided `android-tools`
adb instead; the store path above is what was used, and if it is gone after an update,
`nix-shell -p android-tools --run 'adb devices'` or
`find /nix/store -maxdepth 4 -name adb -type f` finds a replacement.

`frida-server` is not available on this non-rooted device, so nothing here can be done at runtime.

Use the same signing key when reinstalling; a different key requires uninstalling and loses login.

When a patch fails on a new Glovo version, the `PatchException` names the missing target. Re-open
the new APK with jadx/apktool, find the replacement class/method, update the constants and the
compatibility target together.

## 8. Git and release

- **No commits or pushes without explicit user approval.** Prepare and verify the change, then
  stop and wait for the user to say "commit" / "push".
- Default branch: **main**. `dev` exists so semantic-release's back-merge succeeds; releases are
  cut from `main`.
- Use semantic commits:
  - `feat: ...` → minor release
  - `fix: ...` → patch release
  - `chore: ...` / `docs: ...` → no release
- Do not create tags or GitHub releases by hand. `.github/workflows/release.yml` and
  `.releaserc` handle the version, bundle, changelog, README patch list and `dev` back-merge.
- The release asset is `patches-<version>.mpp`; `patches-list.json` and `patches-bundle.json` are
  generated.

## 9. Security / hygiene

- Never commit `local.properties`, `~/.gradle/gradle.properties`, signing keys or API keys.
- No proprietary APK/XAPK redistribution in the repo.
- Do not add a dependency for something the standard library or existing patch code can do.
- Keep patches scoped to the app they target; never weaken TLS, signature checks or app security
  controls. The Anker Make patches do not touch the Ijiami packer, the login flow or the printer
  transport.

## 10. When updating the app version

1. Get the new official XAPK, read `manifest.json` for version name/code.
2. Update `Constants.kt` (`AppTarget` and `versionCode`) for the affected app.
3. Re-resolve obfuscated targets with jadx/apktool (Glovo):
   - ads: serial descriptors `ADS_*` and the dispatchers above;
   - maps: `Lms30;->b`, the `GoogleMap` wrapper and the map-options callback;
   - telemetry: third-party SDK classes are stable, app wrappers are not.
4. For Anker Make, check instead that the constants still exist in `libapp.so` (they cannot be
   renamed by R8, but Anker does move endpoints between releases):
   - `app/news/get_popups` and the four `dts-log*.anker.com/sa?project=` URLs, each exactly once;
   - the `ReceiveFileActivity` `VIEW` filters and the SensorsData provider in the manifest.
5. Update every hardcoded literal/class in the affected patch.
6. Build, run the harness, install and test the changed feature.
7. Update this file with any changed target or behaviour.

Note that the Anker Make lint will not tell you a literal moved: `DartSnapshot` fails loudly with
the literal in the message, so a build that applies cleanly on the wrong version is impossible.
