# Symfonium

Package `app.symfonik.music.player`, supported target **16.0.0 TV** (versionCode `227964`, plain
universal Android TV APK, minSdk 29 / Android 10, arm64-v8a + armeabi-v7a + x86 + x86_64).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/symfonium/`](../../patches/src/main/kotlin/dev/hyzor/patches/symfonium/).

| Patch | Default | What it does |
|---|---|---|
| Unlock Premium | on | Forces the license manager's persisted state to the licensed literal (`42` / `0x2a`), makes the suspend native key check return `true`, hides the trial-expiry notice, no-ops the native verdict callback, and spoofs the stock signing certificate in the `X-Android-Cert` header. |

## How the app decides you are premium

The license logic lives in one R8-obfuscated class (`Lffc;` in 16.0.0 TV, anchored by the
Base64 `"KeyCheck"` literal `S2V5Q2hlY2s=`):

- `o()Z` is the root "is licensed" predicate. It reads the persisted license state from the
  `O` state holder (`Long` state, initially `-1`) and compares it with `42` (`0x2a`) using
  `cmp-long`; `42` is the licensed state. It also refreshes the cached state from the license
  service layer.
- `x(J)V` is the synchronized state writer. It stores the state into `O`, then marks the
  manager as initialized (`Q = true`). Startup loading, the purchase callback (`e7d.c`, which
  writes `42L` on a successful purchase) and native restores all go through it.
- `b(Lnr2;)Object` is the suspend native key check. It Base64-decodes `"S2V5Q2hlY2s="` to
  `"KeyCheck"`, asks the native bridge (`Lp59;->p`) for a key result and compares that result
  with the embedded constant `0C4D6E1E46285A9F81030288BAFDFD00`; it returns a boxed `Boolean`.
- `A(Lnr2;)Object` formats the trial end date for the trial notice; on failure it returns the
  `"Probably soon"` fallback. The settings notice flags are
  `settings.notice.trial.infinite` and `settings.notice.trial.expiring`.
- `app.symfonik.init.HandlerInitializable$handler$1.init(I)V` is the callback that native
  `libsymfonik.so` invokes with its verdict; it forwards the verdict to `ffc.y(I)`.
- `libsymfonik.so` is loaded by `app.symfonik.crypto.internal.LibSymfonikWrapper` and receives
  the handler; the Java check above and the native verdict both gate playback and premium
  features.

## What the patch changes

| Patch | Class / method | Effect |
|---|---|---|
| Unlock Premium | `Lffc;->x(J)V` | inserts `const-wide p1, 0x2a` at index 0, so every license-state write stores `42` (licensed). The literal is read from the `cmp-long` comparison in `o()Z` rather than hardcoded. |
| Unlock Premium | `Lffc;->b(Lnr2;)Ljava/lang/Object;` | inserts `sget-object v0, Boolean;->TRUE; return-object v0` at index 0, so the native key check returns `true` instead of comparing the native key result with the embedded constant. |
| Unlock Premium | `Lffc;->A(Lnr2;)Ljava/lang/Object;` | inserts `const/4 v0, 0x0; return-object v0` at index 0, so the trial-expiry text is null and the trial notice is hidden. |
| Unlock Premium | `app.symfonik.init.HandlerInitializable$handler$1;->init(I)V` | inserts `return-void` at index 0, so the native verdict cannot forward a failure that halts playback. |
| Unlock Premium | `Lkn5;->…` (Firebase Installations request builder) | `SpoofCertificateHeaderPatch` inserts `const-string` with the stock signer's SHA-1 (`FA7CE66A8F285A03BEA65C6B229BCD0E434663BF`) before the `addRequestProperty` call for `X-Android-Cert`. |

The `e7d` live purchase path is untouched: nothing contacts Play Billing or changes
server-side state. The patch is client-side only.

## First-run onboarding

Applies to 16.0.0 TV on a clean install (verified 2026-12-24, Android TV emulator
`Television_4K`, `sdk_google_atv64_x86_64`, API 36, 3840 x 2160 / 640 dpi, patched build). No
account, sign-in or Play purchase is needed; the only runtime permission is audio access.

1. The app opens `app.symfonik.ui.StartActivity` on the **Welcome to Symfonium** page:
   *Where are your audio files located?* with two cards — **On this device** (highlighted by
   default) and **On a network server or cloud provider** — and the note *this application is
   paid and includes a fully functional free trial*. No expired-trial dialog or purchase screen
   appears on the patched build.
2. Press **On this device** → the *Grant the necessary permission, then press Finish.* page.
   The **Audio permission** card has a **Grant** button; press it → the system dialog *Allow
   Symfonium to access music and audio on this device?* → **Allow**. The card changes to
   **Granted**. Shortcut for automation:
   `adb shell pm grant app.symfonik.music.player android.permission.READ_MEDIA_AUDIO` before
   pressing Finish.
3. The **Advanced** section keeps **Scrape additional artist metadata** and **Generate missing
   thumbnails from songs** on by default. Press **Finish** (bottom right; **Back** is bottom
   left).
4. The app opens the home screen: the top row shows **Shuffle**, **Track mix**, **Album mix**,
   **Decade mix** and **Source filter**; **Recently added albums**, **Rediscover albums**,
   **Random artists** and **Random albums** all say **Nothing to display** on an empty library.
   There is no trial warning or *Unlock Symfonium* banner. The left rail has **Home**,
   **All albums**, **Artists**, **Playlists**, **Search**, **Library**, **Settings** and
   **Now playing**.
5. Press **DPAD_DOWN** six times from Home to reach **Settings** in the left rail, then
   **DPAD_CENTER** (Home → All albums → Artists → Playlists → Search → Library → Settings).
   The Settings page has a Dismissible manufacturer-optimisation warning card at the top, a
   **Find an option or feature…** search field, and the category list. Scroll to
   the bottom: **Translations** and the **About** group (**Rate the application**, **Help**,
   **Contact support**, **Changelog**, **About**). No *Your free trial will expire on:* row is
   shown. Open **About** to confirm **Symfonium — Version 16.0.0 TV (227964)**.

Shortcut: `adb shell am start -n app.symfonik.music.player/app.symfonik.ui.StartActivity`
skips the launcher; the wizard still appears on a fresh data directory.

## Port notes

This is a port of the Symfonium "Unlock premium" patch in
[hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches)
(`app.morphe.patches.symfonium.misc.premium`, GPL-3.0-only), which supports the mobile
15.0.1/15.1.0/16.0.0 bundles and the TV 14.0.0/15.1.0 bundles. Upstream's `IsLicensedFingerprint`,
`LicenseStateWriterFingerprint`, `LicenseKeyCheckFingerprint`, `TrialExpiryTextFingerprint` and
`NativeVerdictHandlerFingerprint` all resolve unchanged on the TV 16.0.0 build: the license
manager is again `Lffc;` (`o()Z`, `x(J)V`, `b(Lnr2;)Object`, `A(Lnr2;)Object`), the key-check
string and `"Probably soon"` literal are unchanged, and `HandlerInitializable$handler$1.init(I)V`
keeps its unobfuscated name. The `TrialExpiryTextFingerprint` omits the old
`Ljava/io/Serializable;` return-type filter, matching upstream's 16.0.0 change; in the TV build
the method returns `Ljava/lang/Object;`.

The repository's shared `SpoofCertificateHeaderPatch` supplies the `X-Android-Cert` rewrite
through the patcher's `packageMetadata.signingCertificates` map. The tested artifact is the
plain universal TV APK from APKMirror (file
`app.symfonik.music.player_16.0.0_TV-227964_minAPI29(arm64-v8a,armeabi-v7a,x86,x86_64)(nodpi)_apkmirror.com.apk`),
so `Constants` declares `ApkFileType.APK` and `FormFactor.TV`; upstream declares
`ApkFileType.APKS`. Version code `227964` is the TV branch (mobile 16.0.0 is `127962`).

## Known issues and limits

- Client-side only: server-side account entitlements, sync accounts and anything Symfonium's
  backend enforces still follow the real account. Re-signing can break Google/Firebase sign-in
  or Play Billing purchase/restore; the patch keeps the client gates open instead.
- The native `libsymfonik.so` is not modified. Its Java key check and verdict callback are
  neutralized; if a future build enforces another native check before those callbacks, re-resolve
  it.
- The fingerprint names are R8 output and move between builds; the class anchor is the
  `S2V5Q2hlY2s=` literal, so a build where that literal disappears needs a new fingerprint.
- `SpoofCertificateHeaderPatch` only rewrites request-builder header writes matching
  `X-Android-Cert` plus `addRequestProperty`/`setRequestProperty`; a future HTTP client change
  needs a new fingerprint.

## Verification

Static (2026-12-24, `patches-1.25.0-dev.1.mpp`, Morphe Desktop CLI 2.8.0):

- `python3 tools/verify_fingerprints.py` resolves all five target methods (`Lffc;->o()Z`,
  `Lffc;->x(J)V`, `Lffc;->b(Lnr2;)Object`, `Lffc;->A(Lnr2;)Object`,
  `HandlerInitializable$handler$1;->init(I)V`) and the three string anchors (`S2V5Q2hlY2s=`,
  `Probably soon`, `X-Android-Cert`) on the stock TV 16.0.0 APK.
- Applied with `--exclusive -e "Unlock Premium" --validate`: all five fingerprints matched
  once, `Changed 3 of 18527 classes to mutable` (only `Lffc;`, `Lkn5;` and
  `HandlerInitializable$handler$1;`), signed with the project key
  (`07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a`).
- Patched APK readback (`out/symfonium-16.0.0_TV-patched.apk`): `Lffc;->x(J)V` starts with
  `const-wide p1, 0x2a`; `Lffc;->b` starts with `sget-object v0, Boolean;->TRUE; return-object
  v0`; `Lffc;->A` starts with `const/4 v0, 0x0; return-object v0`; `init(I)V` starts with
  `return-void`; `kn5` has `const-string v0, "FA7CE66A8F285A03BEA65C6B229BCD0E434663BF"`
  before the `URLConnection.addRequestProperty` call for `X-Android-Cert`. The `apply` log
  contains no `ERROR` line.

Device (2026-12-24, Android TV emulator `Television_4K`, `sdk_google_atv64_x86_64`, API 36,
x86_64, 3840 x 2160 / 640 dpi, patched APK installed clean, no Play account/purchases):

- The clean-install onboarding above completed without a crash: cold start on `StartActivity`,
  *Welcome to Symfonium* → *On this device* → audio permission **Grant**/**Allow** → **Finish**
  → home screen. The **Settings → About** page reads **Version 16.0.0 TV (227964)**.
- No trial banner, *Unlock Symfonium* purchase screen, or *Your free trial will expire on:* row
  appears on the home or Settings pages. `logcat` has no `FATAL EXCEPTION`, no
  `AndroidRuntime` crash from the app, and no `[Symfonik]`/native library load failure; the
  process stays alive after leaving the app.
- Screenshots: `.tmp/symfonium/16.0.0_TV/screenshots/01-launch.png` through `09-about.png`
  (welcome, permission flow, home, Settings, About).

Not exercised: playing local/network media (no library was populated, so the native key-check
playback path was only verified statically plus by absence of a native failure), Cast/network
providers, Play Billing purchase/restore, and a physical Android TV device.
