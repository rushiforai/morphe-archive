# Symfonium

Package `app.symfonik.music.player`, supported target **16.0.0 TV** (versionCode `227964`, plain
universal Android TV APK, minSdk 29 / Android 10, arm64-v8a + armeabi-v7a + x86 + x86_64).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/symfonium/`](../../patches/src/main/kotlin/dev/hyzor/patches/symfonium/).

*Unlock Premium* is the only patch, and it is on by default.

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

The `e7d` live purchase path is untouched.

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
   opening this page. If it is already open, the app doesn't notice and **Finish** stays disabled.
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

Port of the Symfonium "Unlock premium" patch in
[hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches)
(`app.morphe.patches.symfonium.misc.premium`, GPL-3.0-only), which supports mobile
15.0.1/15.1.0/16.0.0 and TV 14.0.0/15.1.0. All five upstream fingerprints resolve unchanged on TV
16.0.0. `TrialExpiryTextFingerprint` has no return-type filter, because the type differs between builds
(`Serializable` before, `Object` here). The tested artifact is APKMirror's plain universal TV APK, so
`Constants` declares `ApkFileType.APK` and `FormFactor.TV`. Version code `227964` is the TV branch;
mobile 16.0.0 is `127962`.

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

`patches-1.25.0-dev.1.mpp`, Morphe Desktop CLI 2.8.0 (2026-12-24), applied with `--validate`: 3 of
18,527 classes mutable, and every hook in the table confirmed in the patched DEX. Clean install on the
`Television_4K` emulator (API 36, x86_64, no Play account):

- The onboarding above completed without a crash, and **About** reads **Version 16.0.0 TV (227964)**.
- No trial banner, purchase screen or *Your free trial will expire on:* row. `logcat` has no fatal
  exception or native library failure, and the process stays alive after leaving the app.

`tools/device_test.py` on the same emulator (2026-12-27), each time from a clean install:

- The patched build passes every check, including that Settings shows no trial notice.
- The unpatched app fails that check with *Your free trial will expire on:* and a date at the top of Settings, so
  the check proves the patch works. `z47` adds that notice, or *Infinite trial*, unless the state is licensed.

Not exercised: playing local or network media (no library was set up, so the native key-check playback
path is only verified statically), Cast/network providers, Play Billing purchase/restore, and a
physical Android TV device.
