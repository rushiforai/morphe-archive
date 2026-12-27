# Nova Launcher

Package `com.teslacoilsw.launcher`, supported target `9.0.9` (versionCode `90900`, versionName
`90900 (9.0.9)`).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/nova/`](../../patches/src/main/kotlin/dev/hyzor/patches/nova/).

All three patches are on by default.

8.9.5 is not supported: its settings switches change the preference but don't repaint until the screen is
reopened, on the stock APK too. 8.9.6 fixed that in the app.

## Port notes

Two upstream patches cover neighbouring versions, and neither drops in as-is:
[rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches) (8.8.8) patches the static
isPrime gate, the runtime Prime field and the subscription check;
[hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches) (8.8.6) rewrites only the persisted
Prime value.

Most releases rename nearly every obfuscated class: in 9.0.5, 9.0.7 and 9.0.8 all seven pinned method rows in
`verify_fingerprints.py` missed on the first run. 9.0.9 moved only three of them, and every fingerprint matched as
it was. The hooked bodies are instruction-for-instruction the same as in 9.0.8, apart from the version in the
upload string and one constant in the Amplitude initialiser:

| Role | 9.0.8 | 9.0.9 |
|---|---|---|
| static Prime gate | `ve0.l1.b()` | `ve0.m1.b()` |
| Prime field / state initialiser | `jj0.g2` (via `jj0.x2.a`) | unchanged |
| subscription-on-record check | `ag0.g1.w()` | `ag0.h1.A()` |
| Plus check | `ag0.g1.x()` | `ag0.h1.B()` |
| Prime grant | `ag0.j1.a()` | `ag0.l1.a()` |
| unlocker-APK flag / revocation setup | `ve0.l1` | `ve0.m1` |
| analytics consent predicate | `le0.e.V()` | `vm.e0.R()` |
| consent applier | `le0.e.E()` (positive form `C()`) | `vm.e0.F()` (positive form `D()`) |
| Amplitude holder | `wf0.b` | unchanged |
| Novalytics raw upload | `rj0.b` | unchanged |
| ad-mediation config fetch | `bf0.d` | unchanged |
| Firebase/Crashlytics wrapper | `xg0.c` | unchanged |

- **The static gate is matched by shape:** instance and static boolean reads, then a static `(Context)Z`
  call, in a `()Z` public final static method.
- **Another build of the same version can have other names**
  ([issue #174](https://github.com/hyzor/hyzor-morphe-patches/issues/174)). The consent fingerprint pinned
  `Loj0/l;c(Context)` and `Pref3;j()` and failed on a different 9.0.8 build. It now anchors on the
  `korea_analytics_consent` literal between `Enum.ordinal()` and `Boolean.booleanValue()`.
- **Nova's `versionName` is literally `90900 (9.0.9)`.** Morphe compares it exactly, so
  [`Constants.kt`](../../patches/src/main/kotlin/dev/hyzor/patches/nova/shared/Constants.kt) declares the
  full string. `tools/download_app.py` accepts it for a request of `9.0.9`, and the `.tmp` folder uses the
  short form.
- The patched code is spread across six DEX shards, so never assume `classes.dex`.

## How the app decides you are Prime

The Prime boolean is `jj0.g2.h`, held in the `jj0.x2.a` singleton. The settings screens read it
through that holder (the version row uses it to print `Nova Prime` instead of `Nova Launcher`),
and the static gate `ve0.m1.b()` reads it too:

```java
return jj0.x2.a.h || ve0.m1.b /* unlocker APK installed */ || ag0.l1.a(context) /* time-limited grant */;
```

The grant is read from the `nova_prime_grant` preferences (`prime_grant_expires_at_ms`); an
expired grant is removed and `ag0.l1.a(context)` returns false.

The field itself is derived on startup by `jj0.g2.a(SharedPreferences)` from the persisted `"1"`
integer: `h = value != 0` and `c = value == 0x200`, where `0x200` is the value the app writes
when it accepts a direct license or the unlocker APK. The Korean-market Razer device branch in
the same method (it reads `ro.razer.internal.api` through `android.os.SystemProperties`) is the
fingerprint's unique string anchor.

The anti-tamper path is driven by `ag0.h1.A(context)`, the "subscription on record" check:
`subscription_active` must be set in `nova_billing` and `last_verified` younger than 48 hours
(`ag0.h1.D(prefs)`). `ve0.m1.c(context)` returns immediately when it reports a subscription;
otherwise it installs the license revocation setup, and the delayed re-check runnables
(`jc.l` and `ve0.l1`) re-enter through `c()` too. Any of those can end in a reset that writes
`iput-boolean 0, jj0.g2.h` and `jj0.g2.b(0)`, which drops Prime.

The subscription check comes in two forms:

- `ag0.h1.A(context)` — the check above, which the revocation setup consults. The patch forces this one.
- `ag0.h1.B(context)` — the same checks, but it then returns `plus_active`, i.e. whether the
  newer Nova Plus tier is active.

The patch deliberately forces only `A()`. Forcing `B()` as well would report Plus (it changes
`prime_status` to `plus` and unlocks the Nova AI tier), which this Prime patch does not claim.

## What the patch changes

1. `ve0.m1.b()` returns `true`.
2. The `getInt("1", 0)` result in `jj0.g2.a()` is overwritten with `0x200`, so the app starts
   in its own Prime state (`h = true`, `c = true`). The app ends that method with a second
   `getInt("1", 0)` whose result is discarded; the patch inserts after the first read, which is
   the only one followed by `move-result`.
3. `ag0.h1.A(context)` returns `true`. This reports a subscription on record and, because
   `ve0.m1.c()` short-circuits on it, keeps the license revocation path from ever starting.

Only client-side decisions change. Anything Nova asks its backend for still needs a real
account.

## Privacy patches

From [issue #71](https://github.com/hyzor/hyzor-morphe-patches/issues/71). They are independent: one edits
DEX, the other the manifest.

### Disable telemetry

**The consent predicate returns *true* when consent is missing**, so the patch forces it to `true`. Up to
9.0.2 it had the opposite polarity; check this on every port. In 9.0.9 the code lives in `vm/e0`:

- `vm.e0.R(Context)Z` switches on the consent-region enum `oj0/i` (via `oj0/l.c(Context)`):
  `UNKNOWN` → `true`; `KOREA` → `true` while the `korea_analytics_consent` preferences are
  `!defaulted && !answered`, otherwise `!optIn`; `NOT_KOREA` → `false`. `optIn` is the raw
  preference, read as `Pref3.j()` → `Ljj0/r2;l()` (a `Boolean`).
- `vm.e0.D(Context)Z` is the factored positive form, `optIn && !R(ctx)`. Every collection site
  now calls it: the applier `vm.e0.F(Context)` (twice), `NovaApplication.onCreate` (GA4 client
  creation, twice), `NovaLauncher.onStart` (the reporting flag) and `xe0.u.a` (the Amplitude
  initialiser's enable argument).
- `R()` itself is called by `D()`, `c0(Context)` and `ve0/m0.run()`. The dialog gate `E(Context)` decides whether
  to show the Korean consent dialog, and requires `defaulted && !answered`.

So the patch forces `vm.e0.R()` to `true`, which makes `D()` permanently `false`. The applier
`F(Context)` then writes the app's own declined state: GA4 off (`xg0.c`'s `FirebaseAnalytics`
client through `zzez.F(Boolean)`), Crashlytics off (`Lno/c;c(Z)`, which persists
`firebase_crashlytics_collection_enabled`), `Amplitude.setOptOut(true)` via `Lwf0/b;d(Z)`, the
`w60/r` reporting flag off, and the session-replay initialiser skipped. The dialog gate `E()`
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
discards the batch without sending it and stops retrying. `false` would loop the worker against a
removed permission.

The bundled Sentry SDK (`classes5/io/sentry`) is left alone: the app never calls `Sentry.init`,
so it never runs.

**No functional degradation.** Every hook silences a reporter; none changes what the launcher does. That is
why Firebase's Remote Config fetch is not touched (Nova reads feature flags from it) and why going offline
is a separate patch. With *Remove internet…* deselected, `FirebaseInitProvider` still initialises
`FirebaseApp`, Crashlytics logs `Initializing Firebase Crashlytics 20.1.0`, and Remote Config and Firebase
Installations still reach Google. GA4 and Crashlytics collection stay off, because their clients
(`xg0/c.b`/`xg0/c.d`) are only created behind `D()`.

The third collection-enable site, `xe0.u.a(Context)`, reads the raw opt-in preference and re-applies it to
the GA4 and Crashlytics singletons. It is left alone: both writes are null-guarded and those singletons are
never created.

### Remove internet & tracking permissions

A manifest-only patch. It removes seven permissions — `INTERNET`, `AD_ID`,
`ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, both
`BIND_GET_INSTALL_REFERRER_SERVICE` variants and `CHECK_LICENSE` — and sets
`android:enabled="false"` on the 20 Branch Search, Meta Audience Network, Nova FCM and GMS
measurement components. All 20 names are still declared in 9.0.9; the patch fails loudly if
`INTERNET` or the whole component set disappears.

`INTERNET` is the OS-level safeguard: with it gone the launcher cannot reach any endpoint,
including the Firebase collection endpoints its crash reporter would use through Google Play
Services. The core launcher keeps working — home screen, drawer, gestures, widgets, local
backup/restore and local search are all local.

The patch also adds `firebase_messaging_auto_init_enabled=false` to the manifest.
`FirebaseInitProvider` stays enabled, but the flag stops Firebase Messaging from starting its
token sync task (`rp/r.run()`). Without the flag, which stock Nova does not declare,
that task takes the `fiid-sync` partial wakelock while it waits for a push token. With `INTERNET`
removed the wait never ended, so the wakelock was held for good and the device never reached deep
sleep ([issue #203](https://github.com/hyzor/hyzor-morphe-patches/issues/203)).

The SDK would prefer an `auto_init` value saved in the `com.google.firebase.messaging`
preferences over the flag, but nothing in Nova 9.0.5 to 9.0.9 writes one: the only use of
that key in their DEX files is the read (`setAutoInitEnabled` was stripped). Re-check this when
porting.

The cost is the online surface: weather, Nova Now promo cards, Sesame integrations, Nova AI and update
checks stay empty. Deselect the patch to keep them.

## First-run onboarding

9.0.9, clean install: the app opens a welcome card, not the launcher.

1. **Welcome to Nova Launcher** — one **Get started** button in the middle, **Restore backup**
   bottom-left, **Skip setup** bottom-right.
2. Tap **Skip setup**. On a 1080 × 2424 emulator the target is `(898, 2266)`.
3. The home screen appears under the system dialog **"Set Nova Launcher as your default home
   app?"**. The dialog lists Nova Launcher and Pixel Launcher; **Set as default** stays disabled
   until Nova's row `(400, 1240)` is selected, then tap **Set as default** `(834, 1572)`.
   **Cancel** keeps Pixel Launcher as home and changes nothing for the patch checks; setting the
   default is only needed when a check uses the home key. The launcher is already running either
   way.
   **Get started** instead asks for the default launcher first, then goes through three pages with **Next** and
   ends on **All done!** → **Go home**. No paywall appears in it.
4. The flow ends on the home screen. Skip the launcher entirely for a settings check:

   ```bash
   adb shell am start -n com.teslacoilsw.launcher/.preferences.SettingsActivity
   ```

5. In settings the version row is the last group — scroll past **App drawer**,
   **Manage Subscription** (still listed; it is the store paywall, not a gate) and **Select
   default launcher**. `App drawer` → scroll to **Hide apps** is the quickest Prime-gated row to
   tap, and it can render an empty list until the drawer has been opened once (see
   below).

Nothing in this flow needs an account.

## Push registration on a re-signed build

*Enable Prime* and *Disable telemetry* depend on `spoofCertificateHeaderPatch`
([why](../architecture.md#signing-and-what-it-breaks)); *Remove internet & tracking permissions* does not,
because it disables push on purpose. A user's log in
[issue #203](https://github.com/hyzor/hyzor-morphe-patches/issues/203) shows Firebase registration
returning HTTP 403 on a patched 9.0.8 without the fix. Checked statically on 9.0.8 (2026-12-24): the stock
SHA-1 is in the patched DEX. On 9.0.9 the build without
*Remove internet…* logged no Firebase registration error at cold start on a phone, but nobody has confirmed that a
token is issued or that push arrives.

## Verification

9.0.9, built on top of `1.27.0-dev.1`, Morphe CLI 2.8.0, 2026-12-27. The default set applied with `--validate`, 10 of
57,287 classes mutable (the seven hooks and the three classes of the certificate fix), and *Enable Prime* with
*Disable telemetry* applied without the internet patch too. The seven removed permissions, the 20 disabled components
and the messaging flag were confirmed in the patched APK. On a physical Pixel 9 (Android 17), clean install:

- The whole **Get started** flow, home and drawer work. The version row reads `Nova Prime 90900 (9.0.9)`, also 30
  seconds after a restart, and App drawer → **Hide apps** has no `Prime` badge and opens the app picker.
- Cold start: no fatal exception, no `Amplitude` lines, and network calls are denied
  (`android_getaddrinfo failed: EAI_NODATA`/`EPERM`).
- With `INTERNET` kept: no `Amplitude`, `rawDataLog` or mediation lines at cold start, and no denied network calls.
  The stock build was not run for comparison this time; on 9.0.8 it logged 3 `Amplitude` lines.

Checked on 9.0.8 and not repeated: local search, and the `fiid-sync` wakelock (issue #203), which an older build held from
launch and the build with the messaging flag did not. Real deep sleep was not measured. Checked on 9.0.7: the Themes
page and the local Nova Now cards.

Not exercised: updating from 9.0.8 in place, weather, Nova Now's cloud cards, Sesame, Nova AI, widgets, local
backup/restore, the Plus tier, the Korean consent flow and a packet capture. *Manage Subscription* still appears as a
settings row and was not opened.

The **Hide apps** list can be empty if settings are opened before the app drawer has been opened once.
