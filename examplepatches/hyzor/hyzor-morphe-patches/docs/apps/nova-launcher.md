# Nova Launcher

Package `com.teslacoilsw.launcher`, supported target `9.0.7` (versionCode `90700`, versionName
`90700 (9.0.7)`).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/nova/`](../../patches/src/main/kotlin/dev/hyzor/patches/nova/).

| Patch | Default | What it does |
|---|---|---|
| Enable Prime | on | Unlocks the features gated on Nova Prime. |
| Disable telemetry | on | Stops the analytics consent path, Amplitude, the Novalytics upload and the ad-mediation fetch. |
| Remove internet & tracking permissions | off | Removes `INTERNET` and the ad-tracking permissions, and disables the Branch/FCM/GMS components. |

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
to 8.9.6 to 8.9.7, 9.0.1, 9.0.2, 9.0.5 and now to 9.0.7. 8.9.5 stays unsupported; the older targets
are dropped because the bundle supports one version per app.

## Port notes

Two upstream patches cover neighbouring Nova versions and neither drops in as-is:

- [rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches) targets 8.8.8
  and patches the static isPrime gate, the runtime Prime field and the subscription check.
- [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches) targets 8.8.6 and
  rewrites only the persisted Prime value that the settings initialiser reads.

The obfuscated classes move with every release, and 9.0.7 renamed **every** method anchor the
bundle pinned — all seven `verify_fingerprints.py` rows missed on the first run while the three
string anchors survived, exactly as in the 9.0.5 port. Most instruction shapes did not change:
the Prime state initialiser and the subscription check carry no `definingClass` in their
fingerprints, so they matched 9.0.7 as-is once the `verify_fingerprints.py` rows were
re-resolved. Two shapes did move. The static gate's two filter anchors renamed with their
classes, so the gate fingerprint was rewritten to a fully structural shape (no obfuscated
names) and verified to still land on `tz.l1.b()` exactly once. And the consent code was
refactored again: `k0()`
now switches on a region enum instead of calling two boolean helpers, the positive form was
factored into a sibling `l()`, and the Amplitude initialiser gained a trailing `Z` parameter
(its fingerprint is string-only, so it is unaffected).

| Role | 8.8.x (upstream) | 8.9.7 | 9.0.1 | 9.0.2 | 9.0.5 | 9.0.7 |
|---|---|---|---|---|---|---|
| static Prime gate | `wu.v0.b()` | `ix.i1.b()` | `rw.e1.b()` | `rw.e1.b()` | `sw.a1.b()` | `tz.l1.b()` |
| Prime field / state initialiser | `oy.h2` | `b10.k2` | `p00.i2` | `p00.i2` | `a10.o2` | `g40.h2` |
| subscription-on-record check | `lv.c0.w()` | `xx.b0.w()` | `lx.v0.v()` | `lx.w0.v()` | `wx.u0.w()` | `x00.v0.x()` |
| Plus check | — | — | `lx.v0.w()` | `lx.w0.w()` | `wx.u0.x()` | `x00.v0.y()` |
| Prime grant | — | `xx.e0.a()` | `lx.y0.a()` | `lx.z0.a()` | `wx.x0.a()` | `x00.y0.a()` |
| unlocker-APK flag / revocation setup | `wu.v0` | `ix.i1` | `rw.e1` | `rw.e1` | `sw.a1` | `tz.l1` |
| reset runnable | — | — | `da.l` | `da.l` | `da.l` | `ic.l` (also `tz.k1`) |
| analytics consent predicate | — | — | `q0.t.i()` | `q0.t.i()` | `db.t.k0()` (inverted) | `g40.x2.k0()` (inverted, enum) |
| consent applier | — | — | `q0.t.k()` | `q0.t.k()` | `db.t.r()` | `g40.x2.m()` (positive form `l()`) |
| Amplitude holder | — | — | `ix.b` | `ix.b` | `tx.b` | `u00.c` |
| Novalytics raw upload | — | — | `x00.b` | `x00.b` | `i10.b` (`classes5.dex`) | `o40.b` (`classes5.dex`) |
| ad-mediation config fetch | — | — | `xw.c` | `xw.c` | `yw.c` (`classes4.dex`) | `zz.c` (`classes3.dex`) |
| Firebase/Crashlytics wrapper | — | — | `jy.c` | `jy.c` | `uy.c` | `io.c` |

In 9.0.7 the gate (`tz.l1.b`), the unlocker flag (`tz.l1.b` field) and the revocation setup
(`tz.l1.c`) still share one class, and the grant check (`x00.y0.a`) still sits next to the
billing code (`x00.v0`, including the `A(SharedPreferences)` freshness helper). The fingerprints
use instruction shapes rather than obfuscated names wherever possible: the static gate is now
fully structural (instance + static boolean reads, then a static `(Context)Z` call, pinned to
the `()Z` public-final-static shape — verified to match `tz.l1.b()` exactly once under
`--validate`, where earlier ports pinned the field and grant descriptors). The consent
fingerprint still anchors on the `l40/m` region call plus the Korea preferences string, so
re-resolve that one when the obfuscation moves it again.

One naming detail matters for compatibility: Nova's `versionName` is literally
`90700 (9.0.7)`, not `9.0.7`. Morphe compares the version name exactly, so
[`Constants.kt`](../../patches/src/main/kotlin/dev/hyzor/patches/nova/shared/Constants.kt)
declares the full string. The APK carries six DEX shards and the patched code is spread across
all of them, so never assume `classes.dex`.

## How the app decides you are Prime

The Prime boolean is `g40.h2.h`. The settings screens read it directly (the version row uses it
to print `Nova Prime` instead of `Nova Launcher`), and the static gate `tz.l1.b()` reads it too:

```java
return g40.h2.h || tz.l1.b /* unlocker APK installed */ || x00.y0.a(context) /* time-limited grant */;
```

The grant is read from the `nova_prime_grant` preferences (`prime_grant_expires_at_ms`); an
expired grant is removed and `x00.y0.a(context)` returns false.

The field itself is derived on startup by `g40.h2.a(SharedPreferences)` from the persisted `"1"`
integer: `h = value != 0` and `c = value == 0x200`, where `0x200` is the value the app writes
when it accepts a direct license or the unlocker APK. The Korean-market Razer device branch in
the same method (it reads `ro.razer.internal.api` through `android.os.SystemProperties`) is the
fingerprint's unique string anchor.

The anti-tamper path is driven by `x00.v0.x(context)`, the "subscription on record" check:
`subscription_active` must be set in `nova_billing` and `last_verified` younger than 48 hours
(`x00.v0.A(prefs)`). `tz.l1.c(context)` returns immediately when it reports a subscription;
otherwise it installs the license revocation setup, and the delayed re-check runnables
(`ic.l`, `tz.k1`) re-enter through `c()` too. Any of those can end in a reset that writes
`iput-boolean 0, g40.h2.h` and `g40.h2.b(0)`, which drops Prime.

9.0.1 split 8.9.7's single `xx.b0.w(context)` in two, and every later release keeps the split:

- `x00.v0.x(context)` — `subscription_active` plus the 48-hour freshness check. This is the
  method the revocation setup consults, and the one this patch forces.
- `x00.v0.y(context)` — the same checks, but it then returns `plus_active`, i.e. whether the
  newer Nova Plus tier is active.

The patch deliberately forces only `x()`. Forcing `y()` as well would report Plus (it changes
`prime_status` to `plus` and unlocks the Nova AI tier), which this Prime patch does not claim.

## What the patch changes

1. `tz.l1.b()` returns `true`.
2. The `getInt("1", 0)` result in `g40.h2.a()` is overwritten with `0x200`, so the app starts
   in its own Prime state (`h = true`, `c = true`). 9.0.7 ends that method with a second
   `getInt("1", 0)` whose result is discarded; the patch inserts after the first read, which is
   the only one followed by `move-result`.
3. `x00.v0.x(context)` returns `true`. This reports a subscription on record and, because
   `tz.l1.c()` short-circuits on it, keeps the license revocation path from ever starting.

Only client-side decisions change. Anything Nova asks its backend for still needs a real
account.

## Privacy patches

The two privacy patches from [issue #71](https://github.com/hyzor/hyzor-morphe-patches/issues/71)
are independent: one edits DEX, the other the manifest, and neither declares a
dependency on the other. The telemetry patch is on by default; the internet-removal patch is
opt-in because it changes what the launcher can do.

### Disable telemetry (default on)

**The consent predicate flipped polarity in 9.0.5 and was refactored again in 9.0.7.** Up to
9.0.2 the app had one consent predicate (`q0.t.i(Context)Z`) that returned *true* when
collection was allowed, and the patch forced it to `false`. Since 9.0.5 the predicate returns
*true* when consent is **missing**, and the patch forces it to `true`. What changed in 9.0.7 is
the shape around it (`g40/x2`):

- `g40.x2.k0(Context)Z` switches on the consent-region enum `l40/i` (via `l40/m.c(Context)`):
  `UNKNOWN` → `true`; `KOREA` → `true` while the `korea_analytics_consent` preferences are
  `!defaulted && !answered`, otherwise `!optIn`; `NOT_KOREA` → `false`. `optIn` is the raw
  preference, read as `Pref3.j()` → `Lg40/s2;k()` (a `Boolean`). This is 9.0.5's
  `!g || (i && !optIn)` with the region pair folded into the enum and the Korea
  answered-defaulted gate folded into the Korea branch.
- `g40.x2.l(Context)Z` is the factored positive form, `optIn && !k0(ctx)`. Every collection
  site now calls it: the applier `g40.x2.m(Context)` (twice), `NovaApplication.onCreate`
  (GA4 client creation, twice), `NovaLauncher.onStart` (the reporting flag) and `vz/w.a`
  (the Amplitude initialiser's enable argument). In 9.0.5 those sites still re-derived consent
  inline; in 9.0.7 there is one positive predicate to starve.
- `k0()` itself has only two callers, both in `g40/x2`: `l()` and `u0(Context)`, the
  "show the Korean consent dialog" gate, which additionally requires `defaulted && !answered`.

So the patch forces `g40.x2.k0()` to `true`, which makes `l()` permanently `false`. The applier
`m(Context)` then writes the app's own declined state: GA4 off (`FirebaseAnalytics;a(Z)`, the
obfuscated `setAnalyticsCollectionEnabled`), Crashlytics off (`io/c;c(Z)`, which persists
`firebase_crashlytics_collection_enabled`), `Amplitude.setOptOut(true)` via `u00/c;c(Z)`, the
`sr/s` reporting flag off, and the session-replay initialiser skipped. The dialog gate `u0()`
still requires `defaulted && !answered`, so the hook does not introduce a prompt on a device
that never entered that flow.

On top of that the patch keeps three network-level kills, so it still holds if something
re-enables consent:

- the Amplitude initialiser (`u00.c.b`) returns before creating the instance, so no Session
  Replay plugin is loaded (`u00.c.b` stays null; every static wrapper null-checks it),
- the Novalytics raw upload (`o40.b.a`) returns `Boolean.TRUE`,
- the ad-mediation config fetch (`zz.c.a`) returns `null`.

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
offline mode is a separate, opt-in patch instead of a side effect of this one.

The cost of staying functional is that the Firebase SDK's own plumbing still runs:
`FirebaseInitProvider` initialises `FirebaseApp`, Crashlytics logs
`Initializing Firebase Crashlytics 20.1.0`, and the Remote Config fetch plus its Firebase
Installations registration still reach Google. Those are infrastructure calls, not analytics:
GA4 and Crashlytics collection stay off because `g40.x2.m()` writes the declined state, and
because the GA4/Crashlytics clients (`u10/c.b`/`u10/c.d`) are now only created behind `l()` —
in `NovaApplication.onCreate` and inside `m()` itself — so with `k0()` forced they are never
created at all, Korea branch included. (In 9.0.5 the clients were created inside `onCreate`'s
Korea-only inline branch, so on a Korea-configured device they could exist before the applier
turned collection off; 9.0.7's factoring removes even that window.)

The third collection-enable site, `vz/w.a(Context)` (called at the tail of the applier
`m()`), reads the raw opt-in preference and re-applies it to the GA4 and Crashlytics
singletons. It is left alone for the same reason as 9.0.5's `uw.y.a` — it is the launcher's own
consent application, not a reporter — and it stays inert because both writes are null-guarded
and the clients they would touch are only created behind `l()`. Its Amplitude-initialiser
argument does use `l()`, so that part is covered by the consent hook directly.

Making the app silent on the wire is what the internet patch is for.

### Remove internet & tracking permissions (default off)

A manifest-only patch. It removes seven permissions — `INTERNET`, `AD_ID`,
`ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, both
`BIND_GET_INSTALL_REFERRER_SERVICE` variants and `CHECK_LICENSE` — and sets
`android:enabled="false"` on the 20 Branch Search, Meta Audience Network, Nova FCM and GMS
measurement components. All 20 names are still declared in 9.0.7; the patch fails loudly if
`INTERNET` or the whole component set disappears.

`INTERNET` is the OS-level safeguard: with it gone the launcher cannot reach any endpoint,
including the Firebase collection endpoints its crash reporter would use through Google Play
Services. The core launcher keeps working — home screen, drawer, gestures, widgets, local
backup/restore and local search are all local.

The cost is the internet-facing surface: weather, Nova Now promo cards, Sesame integrations,
Nova AI and update checks stay empty. That is why the patch is `default = false` and has to be
selected explicitly.

## First-run onboarding

9.0.7, clean install: the app opens a welcome card, not the launcher
(`screenshots/01-90700-stock-welcome.png`).

1. **Welcome to Nova Launcher** — one **Get started** button in the middle, **Restore backup**
   bottom-left, **Skip setup** bottom-right.
2. Tap **Skip setup**. On a 1080 × 2424 emulator the target is `(898, 2266)`.
3. The home screen appears under the system dialog **"Set Nova Launcher as your default home
   app?"**. **Cancel** keeps Pixel Launcher as home and changes nothing for the patch checks;
   **Set as default** is only needed when a check uses the home key. The launcher is already
   running either way.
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

## Verification

### 9.0.7 (current target)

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

### 9.0.2 and 9.0.1 (retained rollback targets)

Both were verified the same way and stay in `.tmp/nova_launcher/` as rollback backups. 9.0.2
matched all ten anchors and the same three builds behaved as documented above, with
`rw.e1.b()`, `lx.w0.v()`, `p00.i2.a()` and `q0.t.i()` as the hooks. 9.0.1 additionally proved
that Prime survives a force-stop, the Manage Subscription paywall and the 20 s delayed re-check,
and that the privacy patches work alone.

Known emulator quirk, unchanged in 9.0.5 and 9.0.7: the Hide apps list can render empty if the
settings screen is opened before the launcher's app list has been loaded once; opening the app
drawer populates it.

## Retention

`9.0.5` and `9.0.2` are kept as rollback backups (stock APK, the verified patched builds with
their apply JSONs, logs and screenshots); `9.0.1` is dropped when 9.0.7 is added, per the
three-directory cap in `AGENTS.md`. `8.9.5` and `8.9.7` were dropped when 9.0.5 was added: each
held only a 36 MB stock APK, and the retained versions cover the rollback need for a
Prime/telemetry regression.
