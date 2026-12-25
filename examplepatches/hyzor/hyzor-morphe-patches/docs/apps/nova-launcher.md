# Nova Launcher

Package `com.teslacoilsw.launcher`, supported target `9.0.8` (versionCode `90800`, versionName
`90800 (9.0.8)`).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/nova/`](../../patches/src/main/kotlin/dev/hyzor/patches/nova/).

| Patch | Default | What it does |
|---|---|---|
| Enable Prime | on | Unlocks the features gated on Nova Prime. |
| Disable telemetry | on | Stops the analytics consent path, Amplitude, the Novalytics upload and the ad-mediation fetch. |
| Remove internet & tracking permissions | on | Removes `INTERNET` and the ad-tracking permissions, and disables the Branch/FCM/GMS components. |

## Why 8.9.5 is not supported

8.9.5 has a settings regression: its custom switches change the persisted preference but do not
repaint, so almost every toggle looks dead — the row stays in its old state until the screen is
recreated. On a Pixel 9 running Android 17 this reproduced on the stock 8.9.5 APK, not only on a
patched build:

| Build | Show Keyboard switch |
|---|---|
| 8.9.5 stock | tap changes the preference but the switch does not repaint; the new value appears only after leaving and reopening the screen |
| 8.9.6 stock | turns off and on immediately, every tap |
| 8.9.6 + Enable Prime | turns off and on immediately, every tap |

8.9.6 fixed that in the app, every later release keeps the fix, and the bundle moved from 8.9.5
to 8.9.6 to 8.9.7, 9.0.1, 9.0.2, 9.0.5, 9.0.7 and now to 9.0.8. 8.9.5 stays unsupported; the older
targets are dropped because the bundle supports one version per app.

## Port notes

Two upstream patches cover neighbouring Nova versions and neither drops in as-is:

- [rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches) targets 8.8.8
  and patches the static isPrime gate, the runtime Prime field and the subscription check.
- [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches) targets 8.8.6 and
  rewrites only the persisted Prime value that the settings initialiser reads.

The obfuscated classes move with every release. 9.0.7 renamed **every** pinned method anchor
(all seven `verify_fingerprints.py` rows missed on the first run while the three string anchors
survived) and refactored the consent code again (region enum, factored positive form `l()`); its
gate fingerprint was rewritten to a fully structural shape. 9.0.8 moved every anchor again and
again missed all seven pinned rows on the first run while all three string anchors survived, but
needed only descriptor updates: the gate still matches structurally (the `ve0.l0.e()` Context
getter between its boolean reads and its grant call is skipped by the ordered filter), the
Prime state initialiser and the subscription check still match by shape, and the consent
predicate kept its body. The consent fingerprint's region call moved from `Ll40/m;` to
`Loj0/l;`, and every hook landed in a new class (listed below). The manifest patch needed no
change: all seven permissions and all 20 components are still declared in 9.0.8.

| Role | 8.8.x (upstream) | 8.9.7 | 9.0.1 | 9.0.2 | 9.0.5 | 9.0.7 | 9.0.8 |
|---|---|---|---|---|---|---|---|
| static Prime gate | `wu.v0.b()` | `ix.i1.b()` | `rw.e1.b()` | `rw.e1.b()` | `sw.a1.b()` | `tz.l1.b()` | `ve0.l1.b()` |
| Prime field / state initialiser | `oy.h2` | `b10.k2` | `p00.i2` | `p00.i2` | `a10.o2` | `g40.h2` | `jj0.g2` (via `jj0.x2.a`) |
| subscription-on-record check | `lv.c0.w()` | `xx.b0.w()` | `lx.v0.v()` | `lx.w0.v()` | `wx.u0.w()` | `x00.v0.x()` | `ag0.g1.w()` |
| Plus check | — | — | `lx.v0.w()` | `lx.w0.w()` | `wx.u0.x()` | `x00.v0.y()` | `ag0.g1.x()` |
| Prime grant | — | `xx.e0.a()` | `lx.y0.a()` | `lx.z0.a()` | `wx.x0.a()` | `x00.y0.a()` | `ag0.j1.a()` |
| unlocker-APK flag / revocation setup | `wu.v0` | `ix.i1` | `rw.e1` | `rw.e1` | `sw.a1` | `tz.l1` | `ve0.l1` |
| reset runnable | — | — | `da.l` | `da.l` | `da.l` | `ic.l` (also `tz.k1`) | `jc.l` (also `ve0.k1`) |
| analytics consent predicate | — | — | `q0.t.i()` | `q0.t.i()` | `db.t.k0()` (inverted) | `g40.x2.k0()` (inverted, enum) | `le0.e.V()` (inverted, enum) |
| consent applier | — | — | `q0.t.k()` | `q0.t.k()` | `db.t.r()` | `g40.x2.m()` (positive form `l()`) | `le0.e.E()` (positive form `C()`) |
| Amplitude holder | — | — | `ix.b` | `ix.b` | `tx.b` | `u00.c` | `wf0.b` |
| Novalytics raw upload | — | — | `x00.b` | `x00.b` | `i10.b` (`classes5.dex`) | `o40.b` (`classes5.dex`) | `rj0.b` (`classes5.dex`) |
| ad-mediation config fetch | — | — | `xw.c` | `xw.c` | `yw.c` (`classes4.dex`) | `zz.c` (`classes3.dex`) | `bf0.d` (`classes5.dex`) |
| Firebase/Crashlytics wrapper | — | — | `jy.c` | `jy.c` | `uy.c` | `io.c` | `xg0.c` |

In 9.0.8 the gate (`ve0.l1.b`), the unlocker flag (`ve0.l1.b` field) and the revocation setup
(`ve0.l1.c`) still share one class, and the grant check (`ag0.j1.a`) still sits next to the
billing code (`ag0.g1`, including the `z(SharedPreferences)` freshness helper). The fingerprints
use instruction shapes rather than obfuscated names wherever possible: the static gate stays
fully structural (instance + static boolean reads, then a static `(Context)Z` call, pinned to
the `()Z` public-final-static shape — verified to match `ve0.l1.b()` exactly once under
`--validate`, where earlier ports pinned the field and grant descriptors).

Issue #174 reported a 9.0.8 build where the consent fingerprint failed to match while the other
Nova patches applied. The fingerprint was still pinning the country/region helper
`Loj0/l;c(Context)` and the `Lcom/teslacoilsw/launcher/preferences/Pref3;j()` descriptor; it now
anchors on the `korea_analytics_consent` literal plus JDK calls (`java.lang.Enum.ordinal()` before
the string and `java.lang.Boolean.booleanValue()` after it), which still resolves uniquely on the
APKMirror 9.0.8 APK and survives an obfuscation mapping that renames the app's helpers. The issue
reporter's UPM run logged prior low-memory exits, but the failure itself was a clean
`PatchException` after 4.8 s, not an OOM: the fingerprint returned no match and the patcher
completed normally.

One naming detail matters for compatibility: Nova's `versionName` is literally
`90800 (9.0.8)`, not `9.0.8`. Morphe compares the version name exactly, so
[`Constants.kt`](../../patches/src/main/kotlin/dev/hyzor/patches/nova/shared/Constants.kt)
declares the full string. `tools/download_app.py` accepts that parenthesised form for a Nova
requested version (`version_identities_match`), so the `.tmp/nova_launcher/9.0.8/` workdir still
uses the short marketing version. The APK carries six DEX shards and the patched code is spread
across all of them, so never assume `classes.dex`.

## How the app decides you are Prime

The Prime boolean is `jj0.g2.h`, held in the `jj0.x2.a` singleton. The settings screens read it
through that holder (the version row uses it to print `Nova Prime` instead of `Nova Launcher`),
and the static gate `ve0.l1.b()` reads it too:

```java
return jj0.x2.a.h || ve0.l1.b /* unlocker APK installed */ || ag0.j1.a(context) /* time-limited grant */;
```

The grant is read from the `nova_prime_grant` preferences (`prime_grant_expires_at_ms`); an
expired grant is removed and `ag0.j1.a(context)` returns false.

The field itself is derived on startup by `jj0.g2.a(SharedPreferences)` from the persisted `"1"`
integer: `h = value != 0` and `c = value == 0x200`, where `0x200` is the value the app writes
when it accepts a direct license or the unlocker APK. The Korean-market Razer device branch in
the same method (it reads `ro.razer.internal.api` through `android.os.SystemProperties`) is the
fingerprint's unique string anchor.

The anti-tamper path is driven by `ag0.g1.w(context)`, the "subscription on record" check:
`subscription_active` must be set in `nova_billing` and `last_verified` younger than 48 hours
(`ag0.g1.z(prefs)`). `ve0.l1.c(context)` returns immediately when it reports a subscription;
otherwise it installs the license revocation setup, and the delayed re-check runnables
(`jc.l`, `ve0.k1`) re-enter through `c()` too. Any of those can end in a reset that writes
`iput-boolean 0, jj0.g2.h` and `jj0.g2.b(0)`, which drops Prime.

9.0.1 split 8.9.7's single `xx.b0.w(context)` in two, and every later release keeps the split:

- `ag0.g1.w(context)` — `subscription_active` plus the 48-hour freshness check. This is the
  method the revocation setup consults, and the one this patch forces.
- `ag0.g1.x(context)` — the same checks, but it then returns `plus_active`, i.e. whether the
  newer Nova Plus tier is active.

The patch deliberately forces only `w()`. Forcing `x()` as well would report Plus (it changes
`prime_status` to `plus` and unlocks the Nova AI tier), which this Prime patch does not claim.

## What the patch changes

1. `ve0.l1.b()` returns `true`.
2. The `getInt("1", 0)` result in `jj0.g2.a()` is overwritten with `0x200`, so the app starts
   in its own Prime state (`h = true`, `c = true`). 9.0.8 ends that method with a second
   `getInt("1", 0)` whose result is discarded; the patch inserts after the first read, which is
   the only one followed by `move-result`.
3. `ag0.g1.w(context)` returns `true`. This reports a subscription on record and, because
   `ve0.l1.c()` short-circuits on it, keeps the license revocation path from ever starting.

Only client-side decisions change. Anything Nova asks its backend for still needs a real
account.

## Privacy patches

The two privacy patches from [issue #71](https://github.com/hyzor/hyzor-morphe-patches/issues/71)
are independent: one edits DEX, the other the manifest, and neither declares a
dependency on the other. Both patches are on by default. The internet-removal patch also
removes network access, so users who need Nova's online features can deselect it.

### Disable telemetry (default on)

**The consent predicate flipped polarity in 9.0.5 and was refactored in 9.0.7; 9.0.8 keeps that
shape with new names.** Up to 9.0.2 the app had one consent predicate (`q0.t.i(Context)Z`) that
returned *true* when collection was allowed, and the patch forced it to `false`. Since 9.0.5 the
predicate returns *true* when consent is **missing**, and the patch forces it to `true`.
In 9.0.8 the code lives in `le0/e`:

- `le0.e.V(Context)Z` switches on the consent-region enum `oj0/i` (via `oj0/l.c(Context)`):
  `UNKNOWN` → `true`; `KOREA` → `true` while the `korea_analytics_consent` preferences are
  `!defaulted && !answered`, otherwise `!optIn`; `NOT_KOREA` → `false`. `optIn` is the raw
  preference, read as `Pref3.j()` → `Ljj0/r2;l()` (a `Boolean`). This is 9.0.5's
  `!g || (i && !optIn)` with the region pair folded into the enum and the Korea
  answered-defaulted gate folded into the Korea branch.
- `le0.e.C(Context)Z` is the factored positive form, `optIn && !V(ctx)`. Every collection site
  now calls it: the applier `le0.e.E(Context)` (twice), `NovaApplication.onCreate` (GA4 client
  creation, twice), `NovaLauncher.onStart` (the reporting flag) and `xe0.v.a` (the Amplitude
  initialiser's enable argument).
- `V()` itself has only two callers, both in `le0/e`: `C()` and the dialog gate `D(Context)`,
  the "show the Korean consent dialog" gate, which additionally requires
  `defaulted && !answered`.

So the patch forces `le0.e.V()` to `true`, which makes `C()` permanently `false`. The applier
`E(Context)` then writes the app's own declined state: GA4 off (`xg0.c`'s `FirebaseAnalytics`
client through `zzez.F(Boolean)`), Crashlytics off (`Lno/c;c(Z)`, which persists
`firebase_crashlytics_collection_enabled`), `Amplitude.setOptOut(true)` via `Lwf0/b;d(Z)`, the
`w60/r` reporting flag off, and the session-replay initialiser skipped. The dialog gate `D()`
still requires `defaulted && !answered`, so the hook does not introduce a prompt on a device
that never entered that flow.

On top of that the patch keeps three network-level kills, so it still holds if something
re-enables consent:

- the Amplitude initialiser (`wf0.b.c`) returns before creating the instance, so no Session
  Replay plugin is loaded (`wf0.b.b` stays null; every static wrapper null-checks it),
- the Novalytics raw upload (`rj0.b.a`) returns `Boolean.TRUE`,
- the ad-mediation config fetch (`bf0.d.a`) returns `null`.

The Novalytics polarity matters. `SubmitRawDataLogWork` deletes the local batch when the upload
returns `true` and schedules a WorkManager retry when it returns `false`, so returning `true`
discards the batch without sending it and stops retrying. The 8.9.7 upstream patch returned
`false`, which would loop the worker against a removed permission.

The bundled Sentry SDK (`classes5/io/sentry`) is left alone: the app never calls `Sentry.init`,
so it never runs.

### The rule behind this patch: no functional degradation

Every hook above silences a reporter; none of them changes what the launcher does. That rule is
why Firebase's own Remote Config fetch is deliberately **not** touched — Nova reads feature
flags from it, so forcing it to fail would pin those flags to the bundled defaults — and why the
offline mode is a separate patch instead of a side effect of this one. The internet-removal patch
is enabled by default, but can be deselected when Nova's online features are needed.

When the internet-removal patch is deselected to keep Nova online, the Firebase SDK's own
plumbing still runs:
`FirebaseInitProvider` initialises `FirebaseApp`, Crashlytics logs
`Initializing Firebase Crashlytics 20.1.0`, and the Remote Config fetch plus its Firebase
Installations registration still reach Google. Those are infrastructure calls, not analytics:
GA4 and Crashlytics collection stay off because `le0.e.E()` writes the declined state, and
because the GA4/Crashlytics clients (`xg0/c.b`/`xg0/c.d`) are now only created behind `C()` —
in `NovaApplication.onCreate` and inside `E()` itself — so with `V()` forced they are never
created at all, Korea branch included. (In 9.0.5 the clients were created inside `onCreate`'s
Korea-only inline branch, so on a Korea-configured device they could exist before the applier
turned collection off; 9.0.7's factoring removes even that window.)

The third collection-enable site, `xe0.v.a(Context)` (called at the tail of the applier
`E()`), reads the raw opt-in preference and re-applies it to the GA4 and Crashlytics
singletons. It is left alone for the same reason as 9.0.5's `uw.y.a` — it is the launcher's own
consent application, not a reporter — and it stays inert because both writes are null-guarded
and the clients they would touch are only created behind `C()`. Its Amplitude-initialiser
argument does use `C()`, so that part is covered by the consent hook directly.

Making the app silent on the wire is what the internet patch is for.

### Remove internet & tracking permissions (default on)

A manifest-only patch. It removes seven permissions — `INTERNET`, `AD_ID`,
`ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, both
`BIND_GET_INSTALL_REFERRER_SERVICE` variants and `CHECK_LICENSE` — and sets
`android:enabled="false"` on the 20 Branch Search, Meta Audience Network, Nova FCM and GMS
measurement components. All 20 names are still declared in 9.0.8; the patch fails loudly if
`INTERNET` or the whole component set disappears.

`INTERNET` is the OS-level safeguard: with it gone the launcher cannot reach any endpoint,
including the Firebase collection endpoints its crash reporter would use through Google Play
Services. The core launcher keeps working — home screen, drawer, gestures, widgets, local
backup/restore and local search are all local.

The patch also adds `firebase_messaging_auto_init_enabled=false` to the manifest.
`FirebaseInitProvider` stays enabled, but the flag stops Firebase Messaging from starting its
token sync task (`rp/r.run()` in 9.0.8). Without the flag, which stock Nova does not declare,
that task takes the `fiid-sync` partial wakelock while it waits for a push token. With `INTERNET`
removed the wait never ended, so the wakelock was held for good and the device never reached deep
sleep ([issue #203](https://github.com/hyzor/hyzor-morphe-patches/issues/203)).

The SDK would prefer an `auto_init` value saved in the `com.google.firebase.messaging`
preferences over the flag, but nothing in Nova 9.0.5, 9.0.7 or 9.0.8 writes one: the only use of
that key in their DEX files is the read (`setAutoInitEnabled` was stripped). Re-check this when
porting.

The cost is the internet-facing surface: weather, Nova Now promo cards, Sesame integrations,
Nova AI and update checks stay empty. The patch is enabled by default; deselect it if those
online features are needed.

## First-run onboarding

9.0.8, clean install: the app opens the same welcome card, not the launcher
(`screenshots/01-90800-defaults-welcome.png`).

1. **Welcome to Nova Launcher** — one **Get started** button in the middle, **Restore backup**
   bottom-left, **Skip setup** bottom-right.
2. Tap **Skip setup**. On a 1080 × 2424 emulator the target is `(898, 2266)`.
3. The home screen appears under the system dialog **"Set Nova Launcher as your default home
   app?"**. The dialog lists Nova Launcher and Pixel Launcher; **Set as default** stays disabled
   until Nova's row `(400, 1240)` is selected, then tap **Set as default** `(834, 1572)`.
   **Cancel** keeps Pixel Launcher as home and changes nothing for the patch checks; setting the
   default is only needed when a check uses the home key. The launcher is already running either
   way.
4. The flow ends on the home screen. Skip the launcher entirely for a settings check:

   ```bash
   adb shell am start -n com.teslacoilsw.launcher/.preferences.SettingsActivity
   ```

5. In settings the version row is the last group — scroll past **App drawer**,
   **Manage Subscription** (still listed; it is the store paywall, not a gate) and **Select
   default launcher**. `App drawer` → scroll to **Hide apps** is the quickest Prime-gated row to
   tap, and it can render an empty list until the drawer has been opened once (emulator quirk,
   see below).

Nothing in this flow needs an account.

## Push registration on a re-signed build

The shared `spoofCertificateHeaderPatch` sends the stock certificate's SHA-1 in
`X-Android-Cert`, so re-signing alone should not make Firebase refuse the push registration
([why](../architecture.md#signing-and-what-it-breaks)). Here, *Enable Prime* and *Disable
telemetry* depend on it; *Remove internet & tracking permissions* does not, because it disables
push on purpose. Checked statically on 9.0.8 (2026-12-24): the default patch set applies with
`--validate` and the stock SHA-1 is in the patched DEX.

A user's log in [issue #203](https://github.com/hyzor/hyzor-morphe-patches/issues/203) shows
Firebase registration returning HTTP 403 on a patched 9.0.8 without this fix. The fix has not
been run on a device for Nova, and push delivery was not tested.

## Verification

### 9.0.8 (current target)

Toolchain: Morphe CLI **2.7.0** (2.8.0 update offered, not installed), bundle
`patches-1.22.5.mpp`, JDK 21, Pixel_9 AVD (`sdk_gphone64_x86_64`, Android 16 / API 36).
`ANDROID_HOME=~/Android/Sdk` was needed for the build: the default `/opt/android-sdk` has
`android-37.2` but not the `android-37.0` platform AGP asks for.

- `python3 tools/verify_fingerprints.py <stock 9.0.8 apk>` resolves all ten Nova anchors — seven
  methods plus the three string literals — after re-resolving every method anchor (the first run
  missed all seven, as in 9.0.7 and 9.0.5).
- `./gradlew :patches:buildAndroid` passed, including `checkAndroidApi`.
- `fiid-sync` wakelock (issue #203; 2026-12-24, Morphe CLI 2.8.0, same AVD): an older default
  build took it at launch and still held it when last checked. After an in-place update to the
  build with the messaging flag it was absent at 10, 30 and 50 seconds and after a restart, with
  no fatal exception. Real deep sleep was not measured, because that needs a phone.
- The default set applied with `--validate` (`Changed 7 of 57221 classes to mutable`), applying
  `Disable telemetry`, `Enable Prime` and `Remove internet & tracking permissions` together;
  `Disable telemetry` alone also applied with `--validate`.
- Patched DEX read back from the new `classes7.dex` shard: `ve0.l1.b()`, `ag0.g1.w()` and
  `le0.e.V()` start with `const/4 v0, 0x1; return v0`; `jj0.g2.a()` has `const/16 p1, 0x200`
  immediately after the `getInt("1", 0)` move-result; `wf0.b.c()` is `return-void`; `rj0.b.a()`
  is `sget-object Boolean.TRUE`; `bf0.d.a()` is `const/4 v0, 0x0; return-object v0`.
- Patched manifest (`aapt2`): the offline build declares none of the seven permissions
  (`dumpsys package` confirms no `INTERNET`, `AD_ID` or `CHECK_LICENSE`) and all 20 components
  moved to `android:enabled="false"` (`false` count 12 → 32). Signer on both builds is the
  project key (`07c15a63…`).
- Emulator (`sdk_gphone64_x86_64`, Android 16 / API 36):
  - clean install opens the welcome card; **Skip setup** → select Nova Launcher → **Set as
    default** lands on the home screen.
  - Home and app drawer render; local search for "gmail" shows the Gmail result with **Compose**
    and **Search with** (no web suggestions); the Settings version row reads
    `Nova Prime 90800 (9.0.8)`; App drawer settings → **Hide apps** has no `Prime` badge and opens
    the populated app picker instead of the subscription screen.
  - cold start after force-stop: no fatal exception, **0** `Amplitude` lines, 9 network-denial
    lines (`SecurityException: Permission denied (missing INTERNET permission?)`,
    `android_getaddrinfo failed: EAI_NODATA`/`EPERM`).
  - A/B telemetry: stock 9.0.8 cold start logs 3 `Amplitude` SDK lines; the telemetry-only build
    (still holding `INTERNET`) logs **0**, no fatal exception.
  - Screenshots: `01-90800-defaults-welcome.png`, `02-90800-defaults-after-skip.png`,
    `03-90800-defaults-home.png`, `04-90800-defaults-settings.png`,
    `05-90800-defaults-settings-bottom.png`, `06-90800-appdrawer-settings.png`,
    `07-90800-appdrawer-bottom.png`, `08-90800-hideapps.png`,
    `09-90800-home-after-settings.png`, `10-90800-defaults-drawer.png`,
    `11-90800-defaults-search.png` (all under `screenshots/`). Logs:
    `harness/log-defaults.txt`, `harness/log-stock.txt`, `harness/log-telemetry-only.txt`.
  - Not exercised on 9.0.8: weather card fetch, Nova Now, Sesame, Nova AI, widgets, local
    backup/restore, the Themes page, the Plus tier and the Korean consent flow; no packet
    capture. `Manage Subscription` still appears as a settings row and was not opened. The
    Amplitude/network checks and the Hide apps gate were repeated; the Themes, local Nova Now
    cards and 20 s delayed re-check checks from the 9.0.7 record were not.

#### Issue #174 fingerprint hardening

Toolchain: Morphe CLI **2.8.0** (updated from 2.7.0), bundle `patches-1.22.5.mpp` rebuilt from
the working tree, JDK 21, `ANDROID_HOME=~/Android/Sdk`.

- `./gradlew :patches:buildAndroid` passed, including `checkAndroidApi`.
- The default set (`Disable telemetry`, `Enable Prime`, `Remove internet & tracking
  permissions`) applied to the stock 9.0.8 APK with `--validate` (`Changed 7 of 57221 classes
  to mutable`); the structural consent fingerprint resolved exactly once. Patched DEX read back:
  `le0.e.V()` starts with `const/4 v0, 0x1; return v0`, and the signer is the project key
  (`07c15a63…`). Output:
  `out/nova-9.0.8-issue174-defaults.apk` / `out/apply-issue174-defaults.json`.
- Static-only re-check: no emulator or device install was run for this fingerprint-only change.
  The issue reporter's UPM log showed previous low-memory exits, but the failing run itself
  completed with `PatchException: Failed to match the fingerprint…ConsentNotGrantedFingerprint`
  in 4.8 s — an ordinary no-match, not an OOM kill.

### 9.0.7 (retained rollback target)

The earlier 9.0.7 record below predates the default change: in that run “default set” means the
previous Prime + telemetry selection, and internet removal was checked separately. The
all-default combination was re-tested on PR #167 and passes.

#### All-default set (PR #167)

Toolchain: Morphe CLI **2.7.0** (2.8.0 update offered, not installed), bundle
`patches-1.22.4.mpp` (built from PR #167 `d2f984f`), JDK 21, Pixel_9 AVD
(`sdk_gphone64_x86_64`, Android 16 / API 36).

- `./gradlew :patches:buildAndroid` passed, including `checkAndroidApi`.
- The default set applied with `--validate` (`Changed 7 of 54822 classes to mutable`), applying
  `Disable telemetry`, `Enable Prime` and `Remove internet & tracking permissions` together.
- Patched manifest (`aapt2`): `enabled=false` count 12 → 32 (all 20 target components) and none
  of the seven removed permissions is declared; `dumpsys package` confirms no `INTERNET`, `AD_ID`
  or `CHECK_LICENSE`. Signer on the build is the project key (`07c15a63…`).
- Emulator: clean install opens the welcome card; **Skip setup** → role dialog → **Set as
  default** lands on the home screen. Home, drawer, local search (Gmail result with Compose
  shortcut and search providers; no web suggestions), Settings (version row reads `Nova Prime
  90700 (9.0.7)`) and the Themes page all render. Nova Now is off by default; after enabling
  **Show before first page** it opens to its local onboarding (Calendar/Contact cards) and stays
  up. Settings still shows the Theme promo; **Browse themes** opens the Themes page with AI theme
  creation locked behind Nova Plus and built-in/import themes available; logcat notes
  `nova_themes_catalog_url` is absent from Remote Config.
- Cold start after force-stop: no fatal exception, **0** `Amplitude` lines, 9 network-denial
  lines (`SecurityException: Permission denied (missing INTERNET permission?)`,
  `android_getaddrinfo failed: EAI_NODATA`/`EPERM`). Firebase Crashlytics and Remote Config still
  initialise and log their warnings as expected.
- Screenshots: `13-90700-defaults-all-welcome.png`, `14-90700-defaults-all-after-skip.png`,
  `15-90700-defaults-all-home.png`, `16-90700-defaults-all-drawer.png`,
  `17-90700-defaults-all-search.png`, `18-90700-defaults-all-settings.png`,
  `19-90700-defaults-all-themes.png`, `20-90700-defaults-all-settings-bottom.png`,
  `22-90700-defaults-all-settings-search-novanow.png`,
  `23-90700-defaults-all-novanow-toggle.png`, `24-90700-defaults-all-novanow.png`,
  `25-90700-defaults-all-novanow-addcard.png`, `26-90700-defaults-all-cold-home.png` (all under
  `screenshots/`). Log: `harness/log-defaults-all.txt`.
- Not exercised: weather card fetch, Nova Now cloud cards, Nova AI, Sesame, widgets, local
  backup/restore, the Plus tier and the Korean consent flow; no packet capture.

#### Earlier 9.0.7 record (pre-default change)

Toolchain: Morphe CLI **2.6.3**, bundle `patches-1.22.2.mpp` (built from `dev`), JDK 21.

- `python3 tools/verify_fingerprints.py <stock 9.0.7 apk>` resolves all ten Nova anchors — seven
  methods plus the three string literals — after re-resolving every method anchor (the first run
  missed all seven, as in the 9.0.5 port).
- The default set applied with `--validate` (`Changed 7 of 54822 classes to mutable`); the
  telemetry patch alone applied with `--validate` (`Changed 4 of 54822`), so every fingerprint
  matched exactly once. The internet patch applied alone with `--validate`.
- Patched DEX read back from the new `classes7.dex` shard: `tz.l1.b()`, `x00.v0.x()` and
  `g40.x2.k0()` start with `const/4 v0, 0x1; return v0`; `g40.h2.a()` has `const/16 v6, 0x200`
  immediately after the `getInt("1", 0)` move-result; `u00.c.b()` is `return-void`;
  `o40.b.a()` is `sget-object Boolean.TRUE`; `zz.c.a()` is `const/4 v0, 0x0; return-object v0`.
- Patched manifest (`aapt2`): the offline build declares none of the seven permissions
  (`dumpsys package` confirms no `INTERNET`, `AD_ID` or `CHECK_LICENSE`) and 20 components moved
  to `android:enabled="false"` (`false` count 12 → 32, all 20 targets disabled).
- Signer on all three builds is the project key (`07c15a63…`).
- Emulator (`sdk_gphone64_x86_64`, Android 16 / API 36):

  | Build | Result |
  |---|---|
  | stock 9.0.7 | cold start ok; `Amplitude` logs 3 SDK lines |
  | default set | cold start ok, no fatal exception, **0** `Amplitude` lines; version row reads `Nova Prime 90700 (9.0.7)`; App drawer → **Hide apps** has no `Prime` badge and opens the app picker (populated) instead of the subscription screen; Prime still reads after a force-stop and a 20 s wait (delayed re-check window) |
  | telemetry-only | cold start ok, no fatal exception, **0** `Amplitude` lines |
  | internet-only | cold start ok, no fatal exception; 16 socket-failure lines (`android_getaddrinfo failed: EAI_NODATA`/`EPERM`); home screen and app drawer render |

  Screenshots: `screenshots/01-90700-stock-welcome.png`, `02-90700-stock-after-skip.png`,
  `03-90700-stock-home.png`, `04-90700-defaults-welcome.png`, `05-90700-defaults-home.png`,
  `06-90700-settings.png`, `07-90700-settings-bottom.png` (version row),
  `08-90700-appdrawer-settings.png`, `09-90700-appdrawer-bottom.png`,
  `10-90700-hideapps.png`, `11-90700-offline-home.png`, `12-90700-offline-drawer.png`. Logs:
  `harness/log-stock.txt`, `harness/log-defaults.txt`, `harness/log-telemetry-only.txt`,
  `harness/log-internet.txt`.
- Not exercised on 9.0.7: weather, Nova Now, Sesame, Nova AI, widgets, local backup/restore and
  search, no packet capture (so "no telemetry" rests on the stock/patched Amplitude A/B plus the
  DEX hooks), the Plus tier, and the Korean consent flow. `Manage Subscription` still appears as
  a settings row and was not opened; `g40.x2.m()`'s collection-flag writes are verified statically
  only. The Crashlytics SDK still logs `Initializing Firebase Crashlytics 20.1.0` on the patched
  build — that is `FirebaseInitProvider`, not collection.

### 9.0.5 (retained rollback target)

Toolchain: Morphe CLI **2.6.3** (the launcher on this machine has moved past the 2.5.0 in
`AGENTS.md`), bundle `patches-1.16.0.mpp`, JDK 21.

- `python3 tools/verify_fingerprints.py <stock 9.0.5 apk>` resolves all ten Nova anchors — seven
  methods plus the three string literals — after re-resolving every method anchor (the first run
  missed all seven).
- The default set applied with `--validate` (`Changed 7 of 51943 classes to mutable`); the
  telemetry patch alone applied with `--validate` (`Changed 4 of 51943`), so every fingerprint
  matched exactly once. The internet patch applied alone with `--validate`.
- Patched DEX read back from the new `classes7.dex` shard: `sw.a1.b()`, `wx.u0.w()` and
  `db.t.k0()` start with `const/4 v0, 0x1; return v0`; `a10.o2.a()` has `const/16 p1, 0x200`
  immediately after the `getInt("1", 0)` move-result; `tx.b.b()` is `return-void`;
  `i10.b.a()` is `sget-object Boolean.TRUE`; `yw.c.a()` is `const/4 v0, 0x0; return-object v0`.
- Patched manifest (`aapt2`): the offline build declares none of the seven permissions
  (`dumpsys package` confirms no `INTERNET`, `AD_ID` or `CHECK_LICENSE`) and 20 components moved
  to `android:enabled="false"` (`false` count 12 → 32).
- Emulator (`sdk_gphone64_x86_64`, Android 16 / API 36), every build signed with the project key
  (`07c15a63…`):

  | Build | Result |
  |---|---|
  | stock 9.0.5 | cold start ok; `Amplitude` logs 3 SDK lines |
  | default set | cold start ok, no fatal exception, **0** `Amplitude` lines; version row reads `Nova Prime 90500 (9.0.5)`; App drawer → **Hide apps** has no `Prime` badge and opens the app picker (populated) instead of the subscription screen |
  | internet-only | cold start ok, no fatal exception; 25 socket-failure lines (`android_getaddrinfo failed: EAI_NODATA`); home screen and app drawer render |

  Screenshots: `screenshots/01-90500-home.png`, `02-90500-after-skip.png`,
  `03-90500-settings.png`, `04-90500-settings-bottom.png` (version row),
  `05-90500-appdrawer-settings.png`, `06-90500-appdrawer-bottom.png`,
  `07-90500-hideapps.png`, `08-90500-offline-home.png`, `09-90500-offline-drawer.png`. Logs:
  `harness/log-stock.txt`, `harness/log-defaults.txt`, `harness/log-internet.txt`.
- Not exercised on 9.0.5: weather, Nova Now, Sesame, Nova AI, widgets, local backup/restore and
  search, no packet capture (so "no telemetry" rests on the stock/patched Amplitude A/B plus the
  DEX hooks), the Plus tier, and the Korean consent flow. `Manage Subscription` still appears as
  a settings row and was not opened; `db.t.r()`'s collection-flag writes are verified statically
  only. The Crashlytics SDK still logs `Initializing Firebase Crashlytics 20.1.0` on the patched
  build — that is `FirebaseInitProvider`, not collection.

### 9.0.2 and 9.0.1 (previously supported; dropped)

Both were verified the same way. 9.0.2 matched all ten anchors and the same three builds behaved
as documented above, with `rw.e1.b()`, `lx.w0.v()`, `p00.i2.a()` and `q0.t.i()` as the hooks.
9.0.1 additionally proved that Prime survives a force-stop, the Manage Subscription paywall and
the 20 s delayed re-check, and that the privacy patches work alone. 9.0.1 was dropped when 9.0.7
was added and 9.0.2 when 9.0.8 was added, per the three-directory cap.

Known emulator quirk, unchanged in 9.0.5 and 9.0.7: the Hide apps list can render empty if the
settings screen is opened before the launcher's app list has been loaded once; opening the app
drawer populates it.

## Retention

`9.0.7` and `9.0.5` are kept as rollback backups (stock APK, the verified patched builds with
their apply JSONs, logs and screenshots); `9.0.2` is dropped when 9.0.8 is added, per the
three-directory cap in `AGENTS.md`. `9.0.1` was dropped when 9.0.7 was added. `8.9.5` and
`8.9.7` were dropped when 9.0.5 was added: each held only a 36 MB stock APK, and the retained
versions cover the rollback need for a Prime/telemetry regression.
