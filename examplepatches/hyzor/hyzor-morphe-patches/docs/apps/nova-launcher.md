# Nova Launcher

Package `com.teslacoilsw.launcher`, supported target `9.0.2` (versionCode `90200`, versionName
`90200 (9.0.2)`).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/nova/`](../../patches/src/main/kotlin/dev/hyzor/patches/nova/).

| Patch | Default | What it does |
|---|---|---|
| Enable Prime | on | Unlocks the features gated on Nova Prime. |
| Disable telemetry | on | Stops the analytics consent gate, Amplitude, the Novalytics upload and the ad-mediation fetch. |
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
to 8.9.6 to 8.9.7, 9.0.1 and now to 9.0.2. 8.9.5 stays unsupported; the older targets are dropped
because the bundle supports one version per app.

## Port notes

Two upstream patches cover neighbouring Nova versions and neither drops in as-is:

- [rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches) targets 8.8.8
  and patches the static isPrime gate, the runtime Prime field and the subscription check.
- [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches) targets 8.8.6 and
  rewrites only the persisted Prime value that the settings initialiser reads.

The obfuscated classes move with every release. 9.0.1 reshuffles them and splits the old
subscription check into a Prime-level and a Plus-level method; 9.0.2 renames three classes but
keeps both method shapes:

| Role | 8.8.x (upstream) | 8.9.5 | 8.9.6 | 8.9.7 | 9.0.1 | 9.0.2 |
|---|---|---|---|---|---|---|
| static Prime gate | `wu.v0.b()` | `px.b1.b()` | `qx.b1.b()` | `ix.i1.b()` | `rw.e1.b()` | `rw.e1.b()` |
| Prime field / state initialiser | `oy.h2` | `i10.g2` | `j10.h2` | `b10.k2` | `p00.i2` | `p00.i2` |
| subscription-on-record check | `lv.c0.w()` | `fy.d0.w()` | `gy.d0.w()` | `xx.b0.w()` | `lx.v0.v()` | `lx.w0.v()` |
| Plus check | — | — | — | — | `lx.v0.w()` | `lx.w0.w()` |
| Prime grant | — | `fy.g0.a()` | `gy.g0.a()` | `xx.e0.a()` | `lx.y0.a()` | `lx.z0.a()` |
| unlocker-APK flag / revocation setup | `wu.v0` | `px.b1` | `qx.b1` | `ix.i1` | `rw.e1` | `rw.e1` |

In 9.0.2 the revocation setup and the unlocker flag still live on the same class as the gate
(`rw.e1`), and the grant check still sits next to the billing code (`lx.z0`). The fingerprints
use instruction shapes rather than the obfuscated class/method names wherever possible, but the
static gate still anchors on the `p00/i2` field and the `lx/z0` grant call, so re-resolve those
two anchors when the obfuscation moves them again. 9.0.2 moved exactly those two, plus the
consent holder in the privacy patch (`q0.d` -> `q0.t`).

One naming detail matters for compatibility: Nova's `versionName` is literally
`90200 (9.0.2)`, not `9.0.2`. Morphe compares the version name exactly, so
[`Constants.kt`](../../patches/src/main/kotlin/dev/hyzor/patches/nova/shared/Constants.kt)
declares the full string.

## How the app decides you are Prime

The Prime boolean is `p00.i2.h`. The settings screens read it directly (the version row uses it
to print `Nova Prime` instead of `Nova Launcher`), and the static gate `rw.e1.b()` reads it too:

```java
return p00.i2.h || rw.e1.b || lx.z0.a(context);
```

`rw.e1.b` (the field) is set when the separate Nova Prime unlocker APK is installed, and
`lx.z0.a()` is the time-limited grant read from the `nova_prime_grant` preferences.

The field itself is derived on startup by `p00.i2.a(SharedPreferences)` from the persisted `"1"`
integer: `h = value != 0` and `c = value == 0x200`, where `0x200` is the value the app writes
when it accepts a direct license or the unlocker APK.

The anti-tamper path is driven by `lx.w0.v(context)`, the "subscription on record" check:
`subscription_active` must be set in `nova_billing` and `last_verified` younger than 48 hours.
`rw.e1.c(context)` returns immediately when it reports a subscription; otherwise it installs the
license revocation setup, and the delayed re-checks that `rw.c0` and `rw.d1` post after seeing a
Prime field re-enter through `c()` too. Any of those can end in the reset runnable
(`da.l`) writing `"1"` back to 0 and dropping `p00.i2.h`.

9.0.1 split 8.9.7's single `xx.b0.w(context)` in two, and 9.0.2 keeps that split:

- `lx.w0.v(context)` — `subscription_active` plus the 48-hour freshness check. This is the
  method the revocation setup consults, and the one this patch forces.
- `lx.w0.w(context)` — the same checks, but it then returns `plus_active`, i.e. whether the
  newer Nova Plus tier is active.

The patch deliberately forces only `v()`. Forcing `w()` as well would report Plus (it changes
`prime_status` to `plus` and unlocks the Nova AI tier), which this Prime patch does not claim.

## What the patch changes

1. `rw.e1.b()` returns `true`.
2. The `getInt("1", 0)` result in `p00.i2.a()` is overwritten with `0x200`, so the app starts
   in its own Prime state (`h = true`, `c = true`).
3. `lx.w0.v(context)` returns `true`. This reports a subscription on record and, because
   `rw.e1.c()` short-circuits on it, keeps the license revocation path from ever starting.

Only client-side decisions change. Anything Nova asks its backend for still needs a real
account.

## Privacy patches

The two privacy patches from [issue #71](https://github.com/hyzor/hyzor-morphe-patches/issues/71)
are independent: one edits DEX, the other the manifest, and neither declares a
dependency on the other. The telemetry patch is on by default; the internet-removal patch is
opt-in because it changes what the launcher can do.

### Disable telemetry (default on)

`q0.t.i(Context)` is the app's analytics-consent predicate: it reads the opt-in preference
(`Pref3.j()`) and then requires `q0.t.w(Context)` to be false. That single boolean decides four
separate things:

- `NovaApplication.onCreate` gates the Firebase block on it — the block that calls
  `Analytics.zzq(TRUE)` and `Crashlytics.setCrashlyticsCollectionEnabled`. The stock manifest
  already ships `firebase_analytics_collection_enabled`,
  `firebase_crashlytics_collection_enabled` and `google_analytics_adid_collection_enabled` as
  `false`, so this method *is* the runtime re-enable the privacy request describes.
- the same `onCreate` passes it to `ix.b.b(Context, Z, Lx/a)` as Amplitude's enable flag.
- `q0.t.k(Context)` applies it: Firebase/Crashlytics collection flags,
  `Amplitude.setOptOut(!consent)`, and whether `ix.k.c()` (the session-replay/config path) runs.
- `NovaLauncher.onStart` copies it into the reporting flag that short-circuits metrics.

Forcing `i()` to `false` therefore restores the app's own "do not collect" default at all four
call sites at once. All four are telemetry consumers; none drives UI state. On top of that the
patch keeps three network-level kills, so it still holds if something re-enables consent:

- the Amplitude initialiser returns before creating the instance, so no Session Replay plugin
  is loaded (`ix.b.b` stays null; every static wrapper on `ix.b` null-checks it),
- the Novalytics raw upload returns `Boolean.TRUE`,
- the ad-mediation config fetch returns `null`.

The Novalytics polarity matters. `SubmitRawDataLogWork` deletes the local batch when the upload
returns `true` and schedules a WorkManager retry when it returns `false`, so returning `true`
discards the batch without sending it and stops retrying. The 8.9.7 upstream patch returned
`false`, which on 9.0.1 would have looped the worker against a removed permission.

The bundled Sentry SDK (`classes5/io/sentry`) is left alone: the app never calls `Sentry.init`,
so it never runs.

### The rule behind this patch: no functional degradation

Every hook above silences a reporter; none of them changes what the launcher does. That rule is
why Firebase's own Remote Config fetch is deliberately **not** touched — Nova reads feature
flags from it, so forcing it to fail would pin those flags to the bundled defaults — and why the
offline mode is a separate, opt-in patch instead of a side effect of this one.

The cost of staying functional is that the Firebase SDK's own plumbing still runs:
`FirebaseInitProvider` initialises `FirebaseApp` at startup, and the Remote Config fetch plus
its Firebase Installations (FIS) registration still reach Google. Those are infrastructure
calls, not analytics. On a re-signed build FIS even logs `403 Forbidden`, because the signing
certificate is not registered with Nova's Firebase project.

Analytics and crash collection stay off regardless, and not only because of the consent flag:
`jy.c.b` and `jy.c.d` — the `FirebaseAnalytics` and `Crashlytics` clients — are assigned only
inside the two consent-gated blocks, so they stay `null`. That also neutralises the third
collection-enable site, `tw.u.a(Context)`, which reads the raw opt-in preference instead of the
consent predicate: it null-checks both fields, so it becomes a no-op.

Making the app silent on the wire is what the internet patch is for.

### Remove internet & tracking permissions (default off)

A manifest-only patch. It removes seven permissions — `INTERNET`, `AD_ID`,
`ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, both
`BIND_GET_INSTALL_REFERRER_SERVICE` variants and `CHECK_LICENSE` — and sets
`android:enabled="false"` on the 20 Branch Search, Meta Audience Network, Nova FCM and GMS
measurement components.

`INTERNET` is the OS-level safeguard: with it gone the launcher cannot reach any endpoint,
including the Firebase collection endpoints its crash reporter would use through Google Play
Services. The core launcher keeps working — home screen, drawer, gestures, widgets, local
backup/restore and local search are all local.

The cost is the internet-facing surface: weather, Nova Now promo cards, Sesame integrations,
Nova AI and update checks stay empty. That is why the patch is `default = false` and has to be
selected explicitly.

## Verification

### 9.0.2 (current target)

- `python3 tools/verify_fingerprints.py <stock 9.0.2 apk>` resolves all ten Nova anchors — seven
  methods plus the three string literals.
- The default set applied with `--validate` (`Changed 7 of 51207 classes to mutable`), and each
  privacy patch applied alone with `--validate`, so every fingerprint matched exactly once.
- Patched DEX read back from the new `classes7.dex` shard: `rw.e1.b()` and `lx.w0.v()` start with
  `const/4 v0, 0x1; return v0`; `p00.i2.a()` has `const/16 v6, 0x200` immediately after the
  `getInt("1", 0)` move-result; `q0.t.i()` is `const/4 v0, 0x0; return v0`; `ix.b.b()` is
  `return-void`; `x00.b.a()` is `sget-object Boolean.TRUE`; `xw.c.a()` is `return-object null`.
- Patched manifest (`aapt2`): all seven permissions are gone and the 20 target components carry
  `android:enabled="false"`; the default set keeps `INTERNET`.
- Emulator (`sdk_gphone64_x86_64`, Android 16), every build signed with the project key:

  | Build | Result |
  |---|---|
  | stock 9.0.2 | cold start ok; `Amplitude` logs 3 SDK lines |
  | default set | cold start ok, no fatal exception, **0** `Amplitude` lines; version row reads `Nova Prime 90200 (9.0.2)` |
  | internet-only | cold start ok, no fatal exception; no `INTERNET`/`AD_ID`/`CHECK_LICENSE` in `dumpsys package`; sockets fail with `EPERM`/`EAI_NODATA`; home screen and app drawer render |

  Screenshots: `screenshots/01-90200-home.png`, `02-90200-version-row.png`,
  `03-90200-offline-drawer.png`. Logs: `harness/log-stock.txt`, `harness/log-defaults.txt`,
  `harness/log-internet.txt`.
- Not exercised on 9.0.2: weather, Nova Now, Sesame, Nova AI, widgets, local backup/restore and
  search, and no packet capture (so "no telemetry" rests on the stock/patched Amplitude A/B plus
  the DEX hooks).

### 9.0.1 (previous target)

The 9.0.1 port was verified the same way and is kept here for the Prime-specific checks that the
9.0.2 pass did not repeat:

- `--validate` matched all three Prime fingerprints exactly once, and the patched DEX showed
  `rw.e1.b()`/`lx.v0.v()` returning `true` and `p00.i2.a()` overriding the `getInt("1", 0)` result.
- On the same emulator the 9.0.1 build showed `Nova Prime 90100 (9.0.1)`, kept that state after a
  force-stop and after opening the Manage Subscription paywall, and survived the 20 s delayed
  re-check.
- The privacy patches were verified separately on 9.0.1: stock logged 3 `Amplitude` lines where
  the patched build logged none, and the offline build kept its home screen and drawer while
  sockets were denied.
- Known emulator quirk, unrelated to the patches: the Hide apps list renders empty if the
  settings screen is opened before the launcher's app list has been loaded once; opening the app
  drawer populates it.

9.0.1 is no longer a supported target, but its `.tmp/nova_launcher/9.0.1/` directory is kept as
a rollback backup — stock APK, the verified patched builds with their apply JSONs, logs and
screenshots — so a bad 9.0.2 release can be compared against it or rolled back to. Only the
rebuildable parts (decompiled trees, dex dumps) were pruned, per the retention rule in
`AGENTS.md`.
