# Sparkle TV

Package `se.hedekonsult.sparkle`, supported target `2.4.1` (versionCode `204011`, universal APK,
TV only — the manifest requires `android.software.leanback`).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/sparkle/`](../../patches/src/main/kotlin/dev/hyzor/patches/sparkle/).

Both patches are on by default.

## How the app decides you have Plus

The license lives in `se.hedekonsult.utils.LibUtils`, a thin wrapper around the native library
`liblibutilsJNI.so` (shipped for all four ABIs). The model is a bitmask:

```text
LibUtils.h(context, purchases)      native: which Plus flags the Play purchases cover -> int
        │
        ▼
lh/g (billing manager)              stores the mask, then calls back into the UI
        │
        ▼
MainActivity.I(int)                 puts it in the intent extra "sync_internal",
        │                           in every fragment bundle, and in the TaskReceiver broadcast
        ▼
SetupActivity$* arguments hooks     fragments read it back and keep it in their own int field
        (i1(Bundle) in 2.4.1)
```

Every gate then calls the central helper

```text
static boolean y.e(Context, int mask, int required, String prompt)
    if ((mask & required) == required) return true
    ... else pick the purchase-prompt string for `required` ...
```

There are 49 call sites in 2.4.1, so the gatekeeper is the single place that decides every
Plus surface. `MainActivity.onStart` also calls `y.I(Context)`, which returns false and opens
`IncompatibleDeviceActivity` when the device is not a TV (or `allow_incompatible` is unset).

`LibUtils`'s single-letter getters are **not** the user's state — they return the feature's own
bit, and the gatekeeper compares `required` against them to choose a prompt. 2.4.1's prompt switch
pins the getter-to-feature mapping; the numeric bits are the constants the upstream patch
documents and this patch pins:

| Getter | Bit | Resource |
|---|---|---|
| `f()` | `0x1` | multi-source (setup) |
| `e()` | `0x2` | EPG / channel-art cache |
| `c()` | `0x4` | live TV preview |
| `u()` | `0x8` | `notification_purchase_timeshift` |
| `a()` | `0x10` | `notification_purchase_recordings` |
| `v()` | `0x20` | `notification_purchase_vod` |
| `g()` | `0x40` | `notification_purchase_multiview` |
| `b()` | `0x80` | category / channel editing |

### Anti-tamper

The native library stamps a `startup_time` preference and the Java side treats
`value % 10 != 0` as tampering: `TaskReceiver`, `SetupActivity$j$g` and `i0` each schedule a
`Handler`-deferred wipe in that case. Nothing in the DEX writes the key, so the patch seeds
`startup_time = 1000` at the top of `MainActivity.onCreate` (after checking the frame has room
for the injected `v0`–`v3`). `LibUtils.w()` (debugger check) and `LibUtils.y(...)`
(purchase signature verification) are the other native checks; both are neutralised.

## How the app reports telemetry

2.4.1 bundles no ad SDK and no third-party analytics other than Google's Firebase stack, and no
app code calls `FirebaseAnalytics` directly. The telemetry is the SDK's automatic reporting.

`FirebaseInitProvider` initialises `FirebaseApp` on every start. Its
`AnalyticsConnectorRegistrar` component then calls `AppMeasurement`, so Google Analytics for
Firebase starts and reports `first_open`, `session_start`, `user_engagement`, screen views and
the advertising ID by itself. Crashlytics starts through `CrashlyticsRegistrar`; its
`DataCollectionArbiter` (`i9.d0`) reads the
`firebase_crashlytics_collection_enabled` manifest flag and the SDK's own preference. Firebase
Sessions has a separate registrar and reports sessions through DataTransport.

The stock manifest already pins `firebase_crashlytics_collection_enabled=false` (and disables
`SessionLifecycleService`), but that is not sufficient for Crashlytics: the app calls
`FirebaseCrashlytics.setCrashlyticsCollectionEnabled` at startup with the `diagnostics`
preference, and again from *Settings → About → Send diagnostic information*.
That setter writes the SDK preference and takes precedence over the manifest, so enabling the
switch would enable crash collection on the next start too.

## What the patch hooks

| Hook | Why |
|---|---|
| `kh.y.e(Context, int, int, String)Z` | the gatekeeper; forced to `true` (found by signature, because the class name is obfuscated) |
| `kh.y.I(Context)Z` | device check, optional (degrades to stock behaviour if it moves) |
| `MainActivity.I(int)` | forced mask `0xFF`; found by the `sync_internal` literals |
| `MainActivity.onCreate(Bundle)` | seeds `startup_time = 1000` |
| `LibUtils.x(MainActivity)` | skips the native `xpoe32871a` handshake |
| `LibUtils.h(Context, ArrayList)` | billing mask → `0xFF` |
| `LibUtils.w()` | debugger check → `false` |
| `LibUtils.y(Context, String, String)` | purchase signature verification → `true` |
| `LibUtils.f/e/c/u/a/v/g/b()` | feature bits, pinned to the constants above |
| `LibUtils.i..t()` | plan / SKU names, so the UI reads "Plus" |
| `LibUtils.p/q(Context)` | native prompt strings, blanked |
| `SetupActivity$j.i1(Bundle)` | seeds the setup wizard's root mask field before the billing helper is created |
| `SetupActivity$j.g2` | re-asserts the root mask to `0xFF` whenever the overview renders (the billing callbacks also write it; the failure one stores `0`) |
| `SetupActivity$a/$c/$e/$g/$i/$l.i1` | clamps each setup fragment's cached `sync_internal` to `0xFF` |
| `res/values/dimens.xml` | caps `movie/series_image_background_*` at 960 x 540dp (see below) |

`LibUtils` method names are pinned by the native library and have not changed since 2.3.1; the patch looks
them up by name and exact signature.

The setup wizard needs its own hooks. Its fragments (`SetupActivity$a` … `$l`) read `sync_internal` from
their arguments and keep it in an `int` field, but the root (`SetupActivity$j`) gets its copy from the
**Play Billing callback**. Without Play that callback never runs, and with a billing error it stores `0`,
so the setup screens stay locked (a greyed-out *"Add XMLTV epg (Purchase Sparkle TV Plus)"*) even though the
gatekeeper returns true. That is why the patch seeds the root field, re-asserts it in the updater that
every billing callback calls next, and clamps the six fragments that cache the extra. `$b`, `$d`, `$h` and
`$k` read the extra and discard it; the scan tells them apart by the type of the first field store after
the read.

The methods are found by shape, because R8 renames them on every update. The arguments hook is the only
`(Bundle)V` method in each fragment, and the updater is the only static `(itself)V` method. The
`sync_internal` literal identifies only the six caching fragments: the root's hook does not read it, so
requiring the literal there fails the apply.

### VOD artwork on 4K screens

The VOD screens (`MoviesActivity`, `SeriesActivity`, the details and the player) draw a
full-screen background loaded through Glide, with `movie_image_background_*` and
`series_image_background_*` as the requested size. The stock values are `2000dp` square, so on a
4K TV at 640 dpi (density 4) Glide decodes an 8000 x 8000 ARGB bitmap — 256 MB. Android refuses
to draw it (`Canvas: trying to draw too large(256000000bytes) bitmap`) and force-finishes the
activity, which looks like Movies/Series bouncing straight back to the previous page.

The patch caps those four `dimen` values at `960dp` x `540dp`, which is still 3840 x 2160 at density 4,
while the bitmap drops to 32 MB. The crash was reproduced on the 3840 x 2160 / 640 dpi emulator; both list
screens render with the cap.

## What the Disable tracking patch changes

| Hook | Why |
|---|---|
| `i9.d0.a()Z` | Crashlytics' `DataCollectionArbiter` gate, forced to `false`. The class is located through its `"Crashlytics automatic data collection "` log literal and the method by its `()Z` shape, so R8's renaming of the class does not matter. This is the one gate the app's *Send diagnostic information* switch cannot override, and it also ignores a `firebase_crashlytics_collection_enabled` preference left at `true` by a previous stock install. |
| `firebase_*` / `google_analytics_*` manifest flags | Pin Analytics, Crashlytics and Sessions collection off, and set the GA consent defaults to denied. These stop the SDKs' automatic `first_open`/`session_start`/screen-view reporting and the advertising-ID read, which the app never controls itself. |
| AD_ID / install-referrer permissions | `com.google.android.gms.permission.AD_ID`, `BIND_GET_INSTALL_REFERRER_SERVICE` and both `ACCESS_ADSERVICES_*` permissions are removed. |
| `AppMeasurementService`, `AppMeasurementJobService`, `AppMeasurementReceiver`, `SessionLifecycleService` | The Google Analytics upload paths and the Sessions lifecycle service are disabled so they cannot start or reschedule uploads from the manifest. |

## First-run onboarding

On a TV device the app opens its **setup wizard**, which is the surface the setup hooks unlock.
Clean-install tap path on 2.4.1 (TV emulator, no sign-in or permission needed first):

1. Overview — **Setup input sources** / *Add, edit or remove sources*: **Add new source**,
   **Export configuration**, **Restore configuration**, **Done** (right-hand column).
2. **Add new source** → source-type list: **Playlist (m3u)**, **Xtream Codes**, **HDHomeRun**,
   **Stalker Portal**, **Plex (Beta)**, **Tvheadend**, **Tvheadend (HTSP)**; **Next** / **Back**.
3. Playlist (press OK on it to pick it) → **Enter address** (the app loads it before it goes on, or **Select local playlist**), authentication fields → **Next**.
4. **Add epg sources** page: **Add XMLTV epg** row → *Configure epg source* (**XMLTV epg url**,
   **Select local epg**, **Time offset**) → **Done** / **Cancel**. The first EPG source is free. The unpatched
   app then renames the row to **Add XMLTV epg (Purchase Sparkle TV Plus)**.
5. *Change source settings*: **Name**, **Color**, **Enable channels**, **Channel numbering** →
   **Add** / **Back**. Back on the overview the new source is listed under **Add new source**.
6. **Done** → Finish screen (sync counts per source, e.g. *Channels: 1*) → **Close** →
   `MainActivity` player. Re-running setup later is *Settings → …* / relaunching setup; the
   wizard overview is the same screen.

Shortcut: none recorded (no deep-link/`am start` shortcut — `SetupActivity` and
`SettingsActivity` are not exported).

## Verification

Bundle of 2026-12-12, Morphe CLI 2.6.3, applied with `--validate` (11 classes mutable). Every hook, the
four dimens and the tracking manifest changes were read back from the patched APK.

On the Android TV emulator `Television_4K` (API 36, x86_64, 3840 x 2160 / 640 dpi, no Play Store), with a
local test m3u and XMLTV:

- Cold start reaches `SetupActivity` with no crash, `IncompatibleDeviceActivity` or signature warning, and
  `liblibutilsJNI.so` loads.
- Playlist and EPG setup is unlocked end to end: **Add XMLTV epg** is enabled, the source syncs, and
  `MainActivity` renders its Channels / Program guide / DVR tiles enabled.
- `logcat` shows `FA: App measurement deactivated via the manifest` and `FirebaseSessions: Sessions SDK
  disabled through data collection`, with no event or upload line. (An `FA-SVC … ERR_CONNECTION_REFUSED`
  line comes from Play services itself.) `dumpsys package` has no `AD_ID`, `ACCESS_ADSERVICES_*` or
  install-referrer permission.

`tools/device_test.py` on the same emulator, now with Play but no Google account (2026-12-27), each time from a
clean install:

- The patched build passes every check: a second EPG source can be added, Analytics reports itself disabled and the
  ad permissions are gone. Play billing failed in that run (*In-app billing API version 3 is not supported*), so the
  billing-failure path keeps the setup unlocked too.
- The unpatched app fails the EPG check and all the tracking checks. Its setup buttons do nothing for the first
  seconds, until Google Play has answered.

**Only exercised on 2.4.0**, with the same hooks: live playback, timeshift, VOD and the Movies/Series
screens, DVR, multiview, category/EPG editing, and collection staying off with *Send diagnostic
information* on.

**Not exercised:** a physical TV, and a Play account with or without a Plus purchase.

## Known issues and limits

- The Analytics and Crashlytics SDKs still initialise locally, because removing the Firebase provider
  would break the rest of the SDK startup. Crashlytics can still write records to its local store
  (`Persisting non-fatal event`), but the forced gate keeps them out of the upload queue.
- *Settings → About → Send diagnostic information* remains visible. Flipping it writes the `diagnostics`
  preference and shows a local `installation_id` UUID, which is not uploaded. A fresh install defaults it
  off; an in-place install keeps the previous value, so turn it off once.
- Firebase Installations may still create an installation ID if a Firebase product asks for one. No
  `firebaseinstallations.googleapis.com` access appeared in `logcat`.
- Client-side only: Sparkle's account, sharing and licence checks on the server are untouched.

## Port notes

*Enable Plus* is ported from the `slight-patches` upstream patch, which targets 2.3.1 only. *Disable
tracking* is original.

- 2.3.1 → 2.4.0 moved the mask distribution from `MainActivity` into the billing path (`lh/g` in 2.4.1) and
  the fragment callbacks. 2.4.0 → 2.4.1 was only renames; the anchors are structural now, so the next
  rename should not break them.
- For a new target, re-resolve the Crashlytics gate through its `"Crashlytics automatic data collection "`
  literal and re-check the manifest flag names against the new Firebase SDK.
