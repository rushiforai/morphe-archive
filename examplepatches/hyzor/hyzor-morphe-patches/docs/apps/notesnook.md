# Notesnook

*Streetwriters' notes app. Package `com.streetwriters.notesnook`, target **3.4.18**
(versionCode 4197428, minSdk 24), the four-ABI APKM. Sources under `patches/.../notesnook/`,
extension under `extensions/notesnook/`. Ported from
[hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches) (GPL-3.0-only).*

## How the app decides Pro

Notesnook is a React Native app with a thin native shell (`com.streetwriters.notesnook` is 43
classes); everything the user sees is JS. Pro is decided on the **signed-in user object**:
the `/users/me` response (and every response carrying a top-level `"subscription"`) contains
`subscription.plan` (`3` = Believer, the top tier) and `subscription.status` (`0` = active),
and the JS side reads those two fields everywhere. The decision therefore happens **in the
OkHttp callback that hands response bodies to React Native**, which runs in Java and is not
obfuscated — it belongs to React Native's networking module.

The app's own themes live in MMKV (the `react-native-mmkv-storage` module, instance
`"default"`, key `"appSettings"`): two `lighTheme`/`darkTheme` objects — the `lighTheme`
spelling is the app's — with ids `default-light`/`default-dark`, each holding a `scopes` tree
that repeats the accent (`#008837` stock green) in many roles. Nothing server-side gates the
theme; it is a local settings write.

## What the patches change

Both patches call into a small Java extension (`extensions/notesnook.mpe`, package
`dev.hyzor.extension.notesnook`) and are otherwise hook-and-a-few-instructions. The hooks sit
in unobfuscated third-party module code (React Native's `NetworkingModule`,
`react-native-mmkv-storage`'s `RNMMKVModule`), so they survive Notesnook's own updates; what
moves is the React Native version, which re-anchors the RN hook between releases.

| Patch | Hook | Effect |
|---|---|---|
| Unlock Pro | `NetworkingModule$sendRequestInternal$2.onResponse(Lokhttp3/Call;Lokhttp3/Response;)V` — found through its call to `/NetworkingModule$ResponseHandler;->toResponseData([B)` (ends-with descriptor) | Wraps the response-body byte array in `ProUnlock.rewriteSubscription([B)[B` right before `toResponseData` consumes it. The rewritten array also feeds `NetworkEventUtil.onDataReceived`, so the JS side and the data events agree. |
| Material You theme | `RNMMKVModule.install()Z` — found through its call to `nativeInstall(J, String)V`; the fingerprint pins no defining class, which excludes the generated spec's abstract `install()Z` | Injects *after* the `nativeInstall` invoke: `getReactApplicationContext()` → `MaterialYouTheme.recolorDefaultThemes(Context)V`. |

`ProUnlock.rewriteSubscription` parses the body as JSON, requires a top-level `subscription`
object, forces `plan = 3` and `status = 0`, and re-serialises. Null/empty bodies, bodies over
64 KB, non-user objects (the same callback serves every endpoint) and unparseable bodies pass
through untouched.

`MaterialYouTheme.recolorDefaultThemes` returns early below Android 12, then reflectively
opens MMKV (`getMMKVWithID("default", SINGLE_PROCESS_MODE, null, null)`,
`decodeString(handle, "appSettings", null)` — method names are pinned by the MMKV native
library, not by R8), rewrites `#008837` and the themes' current accent in both default
themes' `scopes` trees to `system_accent1_600` (light) / `system_accent1_500` (dark), and
writes the settings back only when something changed. Community-installed themes (different
ids) and non-accent colours are left alone; re-running is idempotent and follows wallpaper
changes. Everything that throws is caught and logged (`MaterialYouTheme: theme not applied`).

### Why the theme hook differs from upstream

Upstream injects *before* the `nativeInstall` call and writes its context into register
`t0`. Two problems, both fixed here:

1. smali only accepts `[vp][0-9]+` registers (verified against the MorpheApp smali fork's
   lexer at both `5a5249e22f` and `a68ae1212f`), so `move-result-object t0` never assembles.
   Upstream's published patch cannot have applied as written.
2. Injecting after `nativeInstall` is strictly better anyway: `install()` runs `migrate()`
   immediately before it, which is what calls `MMKV.initialize`, so MMKV is usable at that
   point and the recolor works on the same launch instead of depending on a later one.

The scratch register is not a literal: the patch scans the instructions after the injection
point (wide pairs expanded) and takes the lowest local register they never touch, failing the
patch when there is none. In 3.4.18 the remaining body is `const/4 v0, 1; return v0` plus the
not-taken debug-mode branch (`Log.e` uses v0/v1), so the scan resolves v2 — v1 is held by the
failure branch, v2 by the dead high half of the JSI handle wide pair.

## First-run onboarding

Applies to 3.4.18, recorded 2026-12-08 on a clean install:

1. The app opens on a three-page welcome carousel (quotes / "Privacy for everyone" / more
   quotes). The page dots and the *Get started* button sit at the bottom; tapping the
   carousel body pages it, the button is at `[42,2089][1038,2199]` on the 840×1960 emulator
   (uiautomator dump it when in doubt — tapping the carousel text area does nothing useful).
2. *Get started* → **Create account** (email, password, confirm). Top-right has **Use
   offline** — that is the shortcut for the emulator: tap it, then **I understand** in the
   "no sync" dialog.
3. Lands on the notes screen ("Login to encrypt and sync notes / You are not logged in").

The Unlock Pro hook only bites on a signed-in account, so exercising it on the emulator needs
a real email for the verification code — not done here. Notesnook's offline mode makes no
`/users/me` request at all.

## Telemetry audit (no tracking patch)

Unlike most apps in this bundle, Notesnook 3.4.18 has **no telemetry or tracking to disable**;
the audit below is why there is no "Disable tracking" patch. Notesnook's privacy posture is
its product, and the shipped APK matches the open-source code (streetwriters/notesnook,
master as of 2026-12-07).

- **Native DEX:** no analytics, crash or ads SDKs. No Firebase Analytics/Crashlytics (only
  the bare `com.google.android.datatransport` classes of a transitive dependency, with no
  Firebase classes to drive them), no Sentry, AppsFlyer, Amplitude, Segment implementation,
  Countly, PostHog or Datadog; no advertising-ID client (`AdvertisingIdClient` count: 0, the
  `android_id` matches are Android resource attribute names). RN's `NativeSegmentFetcherSpec`
  is core's own segmented-JS-loading spec, not Segment.io.
- **Manifest:** no `AD_ID`, no `ACCESS_ADSERVICES_*`, no install-referrer permission and no
  analytics meta-data. The one telemetry-shaped entry is
  `com.samsung.android.providers.context.permission.WRITE_USE_APP_FEATURE_SURVEY` — an old
  Samsung survey permission, inert because no Samsung SDK ships in the app.
- **JS bundle** (Hermes string table disassembled with hermes-dec): every endpoint belongs to
  a Notesnook service or a platform API — `api/cors/go/app/themes-api.notesnook.com`,
  `auth/subscriptions/payments.streetwriters.co`, `issues.streetwriters.co` (user-composed
  GitHub issues; uncaught errors open that sheet rather than reporting automatically),
  `events.streetwriters.co` (the SSE host the sync client subscribes to for live-change
  notifications — sync infrastructure, not an event collector), `monogr.ph` (publishing),
  the Play-publisher/Amazon receipt-verification hosts behind purchases, and the anonymous
  `clients3.google.com/generate_204` connectivity probe of the background-sync library.
  Support/marketing links (Discord, docs, `aka.ms`) load only when opened.
- **Local logging:** `@notesnook/logger` writes to an on-device SQLite database with 7-day
  rotation, surfaced in Settings → Logs and exported only by the user.

If a future build grows trackers, the fast check is a class-prefix scan over the DEX string
tables (the way `tools/verify_fingerprints.py` reads them), the manifest permission list, and
a hermes-dec pass over `assets/index.android.bundle` — the patch hooks would go into the same
RN networking callback Unlock Pro uses.

## Known issues and limits

- **Unlock Pro needs a signed-in account.** The entitlement rides the user response; there is
  nothing to rewrite in offline mode or logged out.
- **Client-side only.** Storage limits, attachment size, monographs (publishing) and
  SMS-based 2FA are enforced by the server and stay real — same boundary as every other app
  here. Upstream's description carries the same warning.
- **`toResponseData` also serves other endpoints.** The rewrite's `"subscription"` guard and
  JSON parse failure handling keep them byte-identical; the 64 KB cap bounds the parse cost.
- **React Native updates move the callback class.** `NetworkingModule$sendRequestInternal$2`
  is this target's RN version; the fingerprint's ends-with `definingClass` filter on the
  `toResponseData` call is the stable half. Re-derive the anchor when RN bumps.
- **The stock app re-applies its own theme settings.** If the user edits theme colours inside
  Notesnook, the next launch's recolor pass treats their custom accent as "the current
  accent" and replaces it too — by design, the Material You patch owns the accent of the two
  default themes.

## Verification

- **Build:** patches 1.19.1 tree on Morphe Patcher 2.8.2 (smali `a68ae1212f`), bundle applied
  with Morphe Desktop CLI 2.6.3 (`--validate`, both Notesnook patches exclusive). The
  fingerprints each matched exactly one method.
- **Static:** `tools/verify_fingerprints.py` on the stock APKM: all four anchors OK. The
  patched APK's DEX inspected with `dexdump`: the `rewriteSubscription` wrap sits between
  `ResponseBody.bytes()` and the `toResponseData` invoke in `sendRequestInternal$2.onResponse`
  (register v9), and the `recolorDefaultThemes` call sits after `nativeInstall` in
  `RNMMKVModule.install` (context → v2 via `getReactApplicationContext`). Only the four
  `dev.hyzor.extension.notesnook` classes (and no chesscom extension classes) are merged.
- **Device:** emulator `sdk_gphone64_x86_64`, Android 16 (API 36), clean install of the
  patched APK. Cold start without a fatal exception; onboarding walked via *Use offline*;
  after an app restart the accent changed from stock green to the system accent on the notes
  screen (screenshot `05-theme-restart.png`) — Material You verified end to end.
- **Signed-in check (2026-12-08):** signing in with a real Notesnook account through the
  patched build shows **Believer plan** and the 25 GB storage quota in Settings (a free
  account would show the upgrade prompt), with sync working (`06-signed-in-pro.png`) — the
  subscription rewrite is confirmed against the live `/users/me` response. The same screen
  has dark mode on and the dark theme shows the system accent, so the `darkTheme` →
  `system_accent1_500` recolor is verified too.
- **Not exercised:** app lock and the individual premium limit screens (notebook/tag/colour/
  reminder counts) — the Believer plan label and storage quota those limits feed from are
  verified instead. Wallpaper-driven accent changes were not exercised; the extension code is
  upstream's, unchanged apart from the package rename.

## Port notes

- Upstream: hxreborn/morphe-patches' `notesnook` package (`misc/premium`, `theme`) and the
  `extensions/notesnook` module, all GPLv3 with the Section 7(b) credit term kept in the
  extension headers.
- Renamed: package `app.hxreborn.extension.notesnook` → `dev.hyzor.extension.notesnook`
  (descriptors in `Constants.kt` updated in the same change); compatibility is this repo's
  own `NOTESNOOK` (one target, 3.4.18; upstream listed 3.4.12–3.4.17 and typed the artifact
  APKS, this repo pins the tested APKM).
- Re-resolved for 3.4.18: `ResponseHandlerFingerprint` — upstream matched
  `NetworkingModule$ResponseHandler.onResponse` directly, which does not exist in the RN
  build 3.4.18 ships (the Kotlin rewrite moved the callback into the anonymous
  `sendRequestInternal$2`); the fingerprint now anchors on the `onResponse` signature plus
  the `toResponseData` call. `MmkvInstallFingerprint` is unchanged and still matches.
- Rewritten: the theme hook (see "Why the theme hook differs from upstream"); the premium
  hook keeps upstream's `registerD` read but tolerates a 3rc invoke and asserts exactly one
  `toResponseData` call site.
- Upstream's extension unit tests (`ProUnlockTest`, `MaterialYouThemeTest`) were not ported —
  this repo's extension modules carry no test infrastructure; the logic is otherwise
  unchanged.
