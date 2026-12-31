# Notesnook

*Streetwriters' notes app. Package `com.streetwriters.notesnook`, target **3.4.19**
(versionCode 4197429, minSdk 24), the four-ABI APKM. Sources under `patches/.../notesnook/`,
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

Upstream injects *before* the `nativeInstall` call and writes its context into register `t0`. smali only
accepts `[vp][0-9]+` registers, so that never assembles. Injecting after the call is also better:
`install()` runs `migrate()` right before it, which calls `MMKV.initialize`, so MMKV is usable and the
recolor works on the same launch.

The scratch register is not a literal: the patch scans the instructions after the injection point (wide
pairs expanded) and takes the lowest local register they never touch, failing when there is none. In
3.4.19 that is v2.

## First-run onboarding

Applies to 3.4.19, recorded 2026-12-30 on a clean install:

1. The app opens on a three-page welcome carousel (quotes / "Privacy for everyone" / more
   quotes). The page dots and the *Get started* button sit at the bottom; tapping the
   carousel body pages it, and the device flow taps *Get started* by text (tapping the
   carousel text area does nothing useful).
2. *Get started* → **Create account** (email, password, confirm). Top-right has **Use
   offline** — that is the shortcut for the emulator: tap it, then **I understand** in the
   "no sync" dialog.
3. Lands on the notes screen ("Login to encrypt and sync notes / You are not logged in").

The Unlock Pro hook only bites on a signed-in account, because offline mode makes no `/users/me`
request at all. Creating an account needs a real email for the verification code. The signed-in result
is under [Verification](#verification).

## Telemetry audit (no tracking patch)

Notesnook 3.4.19 has no telemetry or tracking to disable, which is why there is no "Disable tracking"
patch:

- **Native DEX:** no analytics, crash, ads or advertising-ID SDKs. The bare
  `com.google.android.datatransport` classes come from a transitive dependency with nothing driving
  them, and RN's `NativeSegmentFetcherSpec` is not Segment.io.
- **Manifest:** no `AD_ID`, `ACCESS_ADSERVICES_*`, install-referrer or analytics entries. The Samsung
  `WRITE_USE_APP_FEATURE_SURVEY` permission is inert, because no Samsung SDK ships in the app.
- **JS bundle** (strings read with hermes-dec): every endpoint is a Notesnook service, a purchase
  verification host or the `clients3.google.com/generate_204` connectivity probe.
  `events.streetwriters.co` is the sync client's SSE host, not an event collector.
- **Logs** stay in an on-device SQLite database and leave only when the user exports them.

If a future build grows trackers, check the DEX class prefixes, the manifest permissions and
`assets/index.android.bundle` again; hooks would go into the RN networking callback Unlock Pro uses.

## Known issues and limits

- **Unlock Pro needs a signed-in account.** The entitlement rides the user response; there is
  nothing to rewrite in offline mode or logged out.
- **Client-side only.** Storage limits, attachment size, monographs (publishing) and
  SMS-based 2FA are enforced by the server and stay real — same boundary as every other app
  here.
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

`tools/device_test.py` (2026-12-30, Android 16 emulator, x86_64, clean install): the patched build passes. The
stock build keeps its green `#008837` on the notes screen, so the flow's accent check fails without the patch.
*Unlock Pro* needs a signed-in account, so the flow doesn't cover it.

Patches 1.28.3 tree, Morphe Desktop CLI v2.9.0 (Patcher 2.9.0), both patches applied with `--validate` to
the 3.4.19 APKM (2026-12-30). The patched DEX has both calls in place (`rewriteSubscription` and
`recolorDefaultThemes`) and merges only the Notesnook extension classes. Clean install on an Android 16
(API 36) x86_64 emulator:

- Cold start without a fatal exception. Onboarding is unchanged: three-page carousel → *Get started* →
  *Use offline* → *I understand* → notes screen.
- After an app restart the notes-screen accent changed from stock green to the system accent.
- **Not exercised on 3.4.19:** *Unlock Pro* against a live `/users/me` response (needs a signed-in
  account; last verified on 3.4.18, 2026-12-08, when Settings showed **Believer plan** and the 25 GB
  quota with sync working), app lock, the individual premium limit screens (notebook/tag/colour/reminder
  counts) and wallpaper-driven accent changes.

## Port notes

- Upstream is hxreborn/morphe-patches' `notesnook` package and `extensions/notesnook` module, GPLv3
  with the Section 7(b) credit term kept in the extension headers. The extension package was renamed to
  `dev.hyzor.extension.notesnook`; the logic is otherwise unchanged.
- `ResponseHandlerFingerprint` was re-resolved for 3.4.18: upstream matched
  `NetworkingModule$ResponseHandler.onResponse`, but this RN build has the callback in the anonymous
  `sendRequestInternal$2`. The premium hook also tolerates a 3rc invoke and asserts exactly one
  `toResponseData` call site. In 3.4.19 the callback and `RNMMKVModule.install` layout are
  unchanged, so no fingerprint needed re-resolving.
- Upstream's extension unit tests (`ProUnlockTest`, `MaterialYouThemeTest`) were not ported.
