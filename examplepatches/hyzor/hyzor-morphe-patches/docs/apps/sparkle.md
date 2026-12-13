# Sparkle TV

Package `se.hedekonsult.sparkle`, supported target `2.4.1` (versionCode `204011`, universal APK,
TV only — the manifest requires `android.software.leanback`).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/sparkle/`](../../patches/src/main/kotlin/dev/hyzor/patches/sparkle/).

| Patch | Default | What it does |
|---|---|---|
| Enable Plus | on | Unlocks the Plus features: DVR, timeshift, multiview, VOD, multi-source setup and channel/category editing. Client side only. |
| Disable tracking | on | Stops Google Analytics for Firebase, Crashlytics and Firebase Sessions collection, and removes the advertising-ID and install-attribution permissions. |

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
`DataCollectionArbiter` (`i9.d0` in 2.4.0 and 2.4.1) reads the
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
| `kh.y.e(Context, int, int, String)Z` | the gatekeeper; forced to `true` (found by signature — the class name is obfuscated and moved `ph.b0` → `kh.x` → `kh.y`) |
| `kh.y.I(Context)Z` | device check, optional (degrades to stock behaviour if it moves) |
| `MainActivity.I(int)` | forced mask `0xFF`; found by the `sync_internal` literals (2.4.0 called it `K(int)`, 2.3.1 `H(int)`) |
| `MainActivity.onCreate(Bundle)` | seeds `startup_time = 1000` |
| `LibUtils.x(MainActivity)` | skips the native `xpoe32871a` handshake |
| `LibUtils.h(Context, ArrayList)` | billing mask → `0xFF` |
| `LibUtils.w()` | debugger check → `false` |
| `LibUtils.y(Context, String, String)` | purchase signature verification → `true` |
| `LibUtils.f/e/c/u/a/v/g/b()` | feature bits, pinned to the constants above |
| `LibUtils.i..t()` | plan / SKU names, so the UI reads "Plus" |
| `LibUtils.p/q(Context)` | native prompt strings, blanked |
| `SetupActivity$j.i1(Bundle)` | seeds the setup wizard's root mask field before the billing helper is created (the `(Bundle)V` arguments hook; `g1` in 2.4.0) |
| `SetupActivity$j.g2` | re-asserts the root mask to `0xFF` whenever the overview renders (the billing callbacks also write it; the failure one stores `0`; `e2` in 2.4.0) |
| `SetupActivity$a/$c/$e/$g/$i/$l.i1` | clamps each setup fragment's cached `sync_internal` to `0xFF` |
| `res/values/dimens.xml` | caps `movie/series_image_background_*` at 960 x 540dp (see below) |

`LibUtils` method names are pinned by the native library and were identical in 2.3.1, 2.4.0 and
2.4.1; the patch looks them up by name + exact signature and fails with the signature it wanted
rather than hooking the wrong overload.

The setup wizard needed its own fix, which the first cut of this port missed. Its fragments
(`SetupActivity$a` … `$l`) read `sync_internal` from their arguments in their `(Bundle)V`
arguments hook (`i1` in 2.4.1, `g1` in 2.4.0) and keep it in an `int` field, but the arguments
are built from the parent fragment's copy, and the root (`SetupActivity$j`) gets its copy from
the **Play Billing callback**. On a device where Play is absent, that callback never runs, the
tree stays at 0, and the setup screens stay locked even though the gatekeeper returns true —
observed on the TV emulator as a greyed-out *"Add XMLTV epg (Purchase Sparkle TV Plus)"* while
the overview's *Add new source* still worked (it is shown when no sources exist).

The callback is not the only writer, though: the root's billing-failure callback stores `0`
into the field and then calls the root's static updater. A seed alone would therefore not
survive a Play install that reports an error. The patch does three things:

1. seeds the field in `SetupActivity$j`'s arguments hook, before the billing helper is created;
2. re-asserts `0xFF` at the top of its static `(itself)V` updater (`g2` in 2.4.1, `e2` in 2.4.0),
   which renders the setup rows and is what every billing callback calls next;
3. clamps the store in each of the six fragments that caches the extra
   (`$a`/`$c`/`$e`/`$g`/`$i`/`$l`).

`$b`, `$d`, `$h` and `$k` read the extra and discard it, so they are left alone — the scan tells
them apart by the type of the first field store after the read (object vs `int`), which is also
why upstream's "first int field" heuristic would have failed on `SetupActivity$d` (no `int` field
in 2.4.0).

The arguments hook and the updater are found by shape, not by name: R8 renamed `g1` → `i1` and
`e2` → `g2` in 2.4.1, which is exactly the drift that broke a name-based scan. The hook is the
only `(Bundle)V` method in each fragment; the six caching fragments' hooks are the ones that
read `sync_internal` (the root's hook does not — its field comes from the billing callback, so
the clamp scan keys on the literal but the root seed keys on shape alone). The updater is the
only static `(itself)V` method among the fragments.

### VOD artwork on 4K screens

The VOD screens (`MoviesActivity`, `SeriesActivity`, the details and the player) draw a
full-screen background loaded through Glide, with `movie_image_background_*` and
`series_image_background_*` as the requested size. The stock values are `2000dp` square, so on a
4K TV at 640 dpi (density 4) Glide decodes an 8000 x 8000 ARGB bitmap — 256 MB. Android refuses
to draw it (`Canvas: trying to draw too large(256000000bytes) bitmap`) and force-finishes the
activity, which looks like Movies/Series bouncing straight back to the previous page.

The patch caps those four `dimen` values at `960dp` x `540dp` in an internal resource patch.
That is still 3840 x 2160 at density 4, so a 4K screen loses nothing, while the bitmap drops to
32 MB. It was reproduced on the 3840 x 2160 / 640 dpi emulator (crash before the cap, both list
screens render after it).

## What the Disable tracking patch changes

| Hook | Why |
|---|---|
| `i9.d0.a()Z` | Crashlytics' `DataCollectionArbiter` gate, forced to `false`. The class is located through its `"Crashlytics automatic data collection "` log literal and the method by its `()Z` shape, so R8's renaming of the class does not matter. This is the one gate the app's *Send diagnostic information* switch cannot override, and it also ignores a `firebase_crashlytics_collection_enabled` preference left at `true` by a previous stock install. |
| `firebase_*` / `google_analytics_*` manifest flags | Pin Analytics, Crashlytics and Sessions collection off, and set the GA consent defaults to denied. These stop the SDKs' automatic `first_open`/`session_start`/screen-view reporting and the advertising-ID read, which the app never controls itself. |
| AD_ID / install-referrer permissions | `com.google.android.gms.permission.AD_ID`, `BIND_GET_INSTALL_REFERRER_SERVICE` and both `ACCESS_ADSERVICES_*` permissions are removed. |
| `AppMeasurementService`, `AppMeasurementJobService`, `AppMeasurementReceiver`, `SessionLifecycleService` | The Google Analytics upload paths and the Sessions lifecycle service are disabled so they cannot start or reschedule uploads from the manifest. |

## First-run onboarding

On a TV device the app opens its **setup wizard**, which is exactly the surface the setup patch
unlocks: before the fix its fragments read `sync_internal` as `0` and every paid row rendered
locked ("Add XMLTV epg (Purchase Sparkle TV Plus)"). With the patch the wizard's rows are
usable, and the overview's **Add new source** is available when no sources exist.

Clean-install tap path on 2.4.1 (TV emulator, no sign-in or permission needed first):

1. Overview — **Setup input sources** / *Add, edit or remove sources*: **Add new source**,
   **Export configuration**, **Restore configuration**, **Done** (right-hand column).
2. **Add new source** → source-type list: **Playlist (m3u)**, **Xtream Codes**, **HDHomeRun**,
   **Stalker Portal**, **Plex (Beta)**, **Tvheadend**, **Tvheadend (HTSP)**; **Next** / **Back**.
3. Playlist → **Enter address** (or **Select local playlist**), authentication fields → **Next**.
4. **Add epg sources** page: **Add XMLTV epg** row → *Configure epg source* (**XMLTV epg url**,
   **Select local epg**, **Time offset**) → **Done** / **Cancel**.
5. *Change source settings*: **Name**, **Color**, **Enable channels**, **Channel numbering** →
   **Add** / **Back**. Back on the overview the new source is listed under **Add new source**.
6. **Done** → Finish screen (sync counts per source, e.g. *Channels: 1*) → **Close** →
   `MainActivity` player. Re-running setup later is *Settings → …* / relaunching setup; the
   wizard overview is the same screen.

Shortcut: none recorded (no deep-link/`am start` shortcut — `SetupActivity` and
`SettingsActivity` are not exported).

## Verification

Static:

- `tools/verify_fingerprints.py` resolves every Sparkle anchor on the 2.4.1 APK (26 checks,
  including the Crashlytics `i9/d0.a()Z` gate — the class kept its 2.4.0 name).
- The bundle was applied with `--validate` (Morphe CLI 2.6.3, 2026-12-12; 11 classes mutated
  across both patches: `kh/y`, `MainActivity`, `LibUtils`, `SetupActivity$j`, the six setup
  fragments `$a`/`$c`/`$e`/`$g`/`$i`/`$l`, and Crashlytics' `i9/d0`), and the new DEX
  (`classes2.dex`) was read back with `dexdump` to confirm each injection (`const/16 v0, 0x1;
  return v0` at the top of `kh.y.e` and of the device check `kh.y.I`, `const/16 .., 0xff` at the
  top of `MainActivity.I`, `startup_time = 1000` + `apply()` in `onCreate`, the `0xff` writes to
  `SetupActivity$j.y0` in both `i1` and `g2`, one `const/16 .. 255` clamp in each of the six
  setup fragments, the `LibUtils` constants (`h` → `0xff`, `u` → `0x8`, …), …). The patched APK
  is signed with the project key (`07c15a63…`, `apksigner verify --min-sdk-version 24`).
- The four VOD background dimens read back as `960dp` x `540dp` from the patched APK
  (`aapt2 dump resources`).
- The tracking patch was applied in the same `--validate` run. The patched APK has the twelve
  `firebase_*`/`google_analytics_*` flags, none of the AD_ID/`ACCESS_ADSERVICES_*`/install-referrer
  permissions, and the four analytics components with `android:enabled="false"` (`aapt2 dump
  xmltree`). The new DEX starts `i9/d0.a()Z` with `const/4 v0, 0x0; return v0`.

Device (Android TV emulator `Television_4K`, `sdk_google_atv64_x86_64`, API 36, x86_64,
3840 x 2160 / 640 dpi, local test m3u + XMLTV served from the host at `10.0.2.2:18080`, no Play
Store and no purchases; Morphe CLI 2.6.3 apply of 2026-12-12; the physical-device pass is still
pending):

- Cold start reaches the setup flow (`SetupActivity`) with no crash, no
  `IncompatibleDeviceActivity` and no unknown-signature warning. `liblibutilsJNI.so` loads from
  the patched APK (`classes2.dex` caller, `nativeloader … ok`).
- `Setup input sources` → `Add new source` opens the source-type list (Playlist (m3u), Xtream
  Codes, HDHomeRun, Stalker Portal, Plex (Beta), Tvheadend, Tvheadend (HTSP)) with no purchase
  prompt.
- **Playlist + EPG setup is unlocked end to end**: the Playlist form renders, the wizard fetched
  the test m3u, and the **Add epg sources** page shows **Add XMLTV epg** enabled with no
  *(Purchase Sparkle TV Plus)* suffix — the exact row that was greyed out before the
  setup-fragment mask fix. The XMLTV form and the final *Change source settings* step
  (**Add**) complete, the source appears in the overview, **Done** syncs it
  (*Finish: Channels: 1*) and **Close** lands on `MainActivity`, whose Channels /
  Program guide / DVR tiles all render enabled. No `FATAL EXCEPTION` at any point.
- **Disable tracking**: cold-start `logcat` shows `FA: App measurement deactivated via the
  manifest` and `FirebaseSessions: Sessions SDK disabled through data collection. Events will
  not be sent.`, with no `Logging event` / `Uploading events` / `Upload scheduled` line.
  `adb shell dumpsys package se.hedekonsult.sparkle` lists no `AD_ID`, `ACCESS_ADSERVICES_*` or
  install-referrer permission. (One `FA-SVC … ERR_CONNECTION_REFUSED` line from the GMS core
  process also appears on this emulator — a failed measurement upload attempt by Play services
  itself, not an event log; the app-side deactivation above is what the patch controls.)

Not exercised on 2.4.1: live playback and timeshift (the test m3u's stream URL pointed at the
emulator's own loopback, so the player could only show the fixture's connection error; the
cached playlist was not re-synced to a reachable stream), VOD playback and the Movies/Series
list screens (no VOD source configured; the artwork cap is static-verified above), DVR
scheduling/playback, multiview, and category/EPG editing. All of those were exercised on the
2.4.0 device pass with identical hook semantics (gatekeeper forced true, `0xFF` mask,
`LibUtils.u()` pinning the timeshift bit; the timeshift session/buffer classes are never
touched), but they are **not** re-verified on 2.4.1 — the physical-device pass still owes them.

The billing-failure path (the root's billing-failure callback storing `0`) is **not** exercised
on this emulator because Play is absent. The patch re-asserts the root mask in the static
updater (`g2` in 2.4.1) so that path cannot re-lock the setup wizard, but the claim needs a
physical device with Play installed; a physical-device pass is pending. The *Send diagnostic
information* switch behaviour was verified on the 2.4.0 pass (collection stays off with it on)
and is not re-verified on 2.4.1.

## Known issues and limits

- The Analytics and Crashlytics SDKs still initialise locally; the patch stops collection and
  upload, not the class loading. Crashlytics still installs its exception handler, but its gate
  returns `false` and it does not report. That is deliberate: removing the Firebase provider
  would break the rest of the SDK startup.
- Crashlytics can still write crash/non-fatal records to its local store (verbose `logcat` shows
  `Persisting non-fatal event`), but the forced gate keeps them out of the upload queue; no
  `enqueued to DataTransport`/upload line appears. This is the same local persistence the stock
  build has with *Send diagnostic information* off.
- *Settings → About → Send diagnostic information* remains visible. Flipping it writes the
  app's `diagnostics` preference, calls the Crashlytics setter and generates/displays the app's
  local `installation_id` UUID, but the forced gate keeps collection off and the UUID is not
  uploaded. A fresh install defaults it off; an in-place install preserves the previous value,
  so turn it off once after installing over a build where it was on. Removing the switch or the
  UUID would need a separate resource/UI patch.
- Firebase Installations may still create a Firebase installation ID if a Firebase product asks
  for one. With Analytics, Crashlytics and Sessions off nothing measurement-related is sent; no
  `firebaseinstallations.googleapis.com` access appeared in `logcat`.
- This is client-side only. Sparkle's account, sharing and licence checks are untouched, and a
  server-side entitlement is never changed.

## Port notes

Ported from the `slight-patches` upstream patch, which targets 2.3.1 only. The 2.4.0 drift was
mechanical (obfuscated names) plus one architecture change (the mask distribution moved from
`MainActivity.H(int)` into the billing path around `MainActivity.K(int)` and the fragment
callbacks). Anchors here are structural — gatekeeper by signature, `MainActivity.K` by its
`sync_internal` literal, `LibUtils` by `libutilsJNI` — so the next update should need fewer
re-derivations than the upstream file did.

2.4.1 (versionCode `204011`) drift was purely mechanical, and it caught the one place that was
still name-based: the setup fragments' arguments hook renamed `g1` → `i1` and the overview
updater `e2` → `g2`, the gatekeeper class moved `kh.x` → `kh.y` (device check `H` → `I` in the
same class), the sync distributor renamed `K` → `I`, and the billing wrapper moved `lh/f` →
`lh/g`. Everything else held: `LibUtils`'s 25 JNI-pinned methods are identical (same native
bridge names), the prompt-switch bit mapping (`u/a/v/g`) is unchanged, the Crashlytics gate
kept its `i9.d0.a()Z` name, and the manifest/dimens shapes are unchanged. The setup scan is now
structural (hook = the only `(Bundle)V` method; caching fragments identified by the
`sync_internal` literal; updater = the only static `(itself)V` method), so the next rename
should not break it. One subtlety the rename exposed: the overview root's hook does **not**
read `sync_internal` (its field comes from the billing callback), so requiring the literal in
the root seed selector fails the apply — the literal only identifies the six caching fragments.

The tracking patch is original. For a future target, re-resolve the Crashlytics gate through its
`"Crashlytics automatic data collection "` literal (the class and method names are R8 output) and
re-check the manifest flag names against the new Firebase SDK; the rest of the patch is standard
Firebase Analytics/Crashlytics/Sessions suppression.
