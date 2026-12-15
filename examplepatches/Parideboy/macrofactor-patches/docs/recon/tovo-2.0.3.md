# Tovo 2.0.3 (`com.worldexia.convoy`, versionCode 24)

Native Android app (Compose + MapLibre + Firebase), R8-obfuscated: `classes.dex` and
`classes2.dex` contain 136 named `com/worldexia/convoy/**` classes and ~7000 renamed `defpackage`
ones, so app-side anchors do not survive a release. SDK classes keep their names.

Splits: `base.apk` + `split_config.arm64_v8a.apk` + `split_config.xxhdpi.apk` (154 MB + 32 MB).
Only `base.apk` holds the dexes, so all analysis below is on `base.apk`.

## Subscription stack

Superwall (`com.superwall.sdk.**`, unminified) drives the paywall; its store talks to Play Billing
directly. `TovoApplication.onCreate` calls `Superwall.Companion.configure(...)` with
`shouldPreload(false)` and then `setDelegate(...)`. There is no RevenueCat and no other billing SDK.

## The Pro gate

One method decides everything. In the app's renamed delegate/config holder (`pz4` in 2.0.3):

```smali
.method public static g()Z            # `isPro` for the whole app
    ...
    invoke-static {}, Lc81;->a()Z     # debug build flag
    ...
    invoke-static {}, Lt46;->b()Z     # internal/test override
    ...
    invoke-static {}, Lpz4;->f()Z     # Superwall configured?
    ...
    invoke-virtual {v0}, Lcom/superwall/sdk/models/entitlements/SubscriptionStatus;->isActive()Z
    move-result v0
    return v0
.end method
```

20+ call sites of `pz4.g()` across the UI (`defpackage/hd0`, `ct3`, `ad0`, `cd0`, `eo`, `h56`,
`lq4`, `lu3`, `mu3`, `bo1`, `g84`, …) gate the paywall, the Pro badge, garage builds, paints and
trails. `claimedPro` telemetry reads the same method. No entitlement **id** is ever read, so the
entitlement set can stay empty.

The gate's root is Superwall's single predicate:

```smali
.method public final isActive()Z
    .locals 0
    instance-of p0, p0, Lcom/superwall/sdk/models/entitlements/SubscriptionStatus$Active;
    return p0
.end method
```

`SubscriptionStatus` is a sealed Kotlin class (`Active` / `Inactive` / `Unknown`), so the method is
`instance-of` on the `Active` subtype — the one shape this patch replaces with `const/4 p0, 0x1;
return p0`. The receiver register `p0` is reused, so `.locals 0` stays valid and no register count
changes.

## Anchors used by the patch

| Anchor | Why it survives |
| :--- | :--- |
| `Lcom/superwall/sdk/models/entitlements/SubscriptionStatus;` + `isActive()Z` | SDK class/method names are not R8-renamed; only the host app is |
| empty parameter list, `Z` return | shape check if Superwall ever overloads the predicate |

Not anchored: `pz4.g()` itself. Its name is R8 output for this build only; patching the SDK root
covers every consumer including future ones.

## Backend limits

Tovo's catalog (`assets/garage.json`, `assets/zones.json`) ships in the APK and the Pro flags on
cars/paints/trails are read locally, so the patch reaches them. Account-scoped behaviour that the
backend decides (Firestore user document, cloud drive storage, App Check attestation on a re-signed
build) is not touched by this patch.

## Statistiche dashboards are server-gated

The six dashboard sections (`Giorno per giorno`, `Quanto è lontano`, `Quanto guidi`, `Giorni alla
guida`, `Record personali`, `La tua velocità`) are **not** gated on the device. `ServerStats` carries
`locked: List<String>`, and the sections named there arrive with their fields `null`:

```json
"locked": ["comparisons","dayByDay","whenYouDrive","drivingDays","personalBests","speeds"],
"bars": null, "hourSeconds": null, "weekdaySeconds": null, "speedSeconds": null,
"drivingDays": null, "longestEver": null, ...
```

The payload is produced by `us-central1-convoy-app-prod` from the account's server-side
entitlement, so no bytecode patch can restore it — the client only chooses between two empty
layouts (`ak6.j` branches on a `locked` boolean threaded from `cd0.b`). Out of scope, like cloud
drive storage and the Pro catalog.
