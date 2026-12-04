# Weather 26.11.32: read-only audit of advertising-gate consumers

**This is a historical static investigation of the earlier Splash difference.** The [subsequent resigning-only control](weather-resigning-startup.md) reproduced the startup blocker without any patches or Morphe rebuild. Its precise mechanism remains unknown; the other six prepared candidates were not launched after the stopping condition. The experimental beta records Weather 26.11.32 as having unconfirmed modified-app usability.

The findings below are preserved for the exact APKs originally audited. They exclude several specific mechanisms in the three methods changed by `Disable Yandex Weather ads`. The 26-package-set static build results remain `static_pass`; they do not imply that Weather reaches a usable screen.

## Observed control

The existing API36 workflow observation reached `ContainerActivity` and consent UI with the original Weather APK. Its six-patch variant remained on `SplashActivity` for 60 seconds. Both processes survived and the crash-buffer checks found no Weather crash. These observations distinguish process survival from startup readiness. The runtime package came from CI bundle source 31284, with an ephemeral CI signer; it is not the same signed APK as the private static build. Exact hashes and provenance are in the JSON.

## Native advertising gates

`Ltq.isEnabled` and `Lsq.invokeSuspend` still call `Ltq.c()` before testing the patched `enabled` value. Null configuration follows the original false path. The code skipped after false reads the current session count from `Lsaj.b → Lsnh.a → Lmll.getValue`, whose implementation is an atomic current-value read with null-sentinel conversion. No initialization, subscription, state emission or callback is hidden inside that getter.

`Lsq.invokeSuspend` has no suspension point: its result is boxed Boolean false, not the coroutine-suspended singleton. The unchanged callers `AdManager.h/i` use their existing false paths to produce a Kotlin failure result. The enclosing load code handles that failure and `AdsState` changes its state to `Lxv$b` before returning.

The async predicate also has an earlier caller: `Lwv` selects the placeholder state before `AdsState` waits for the view mutex. False selects `Lxv$b`; it does not skip that wait. This point must not be described as if every async predicate call occurred after the mutex. The view-creation code closes the relevant dependency: `Luv.a` passes the `Lqv` factory to AndroidView without a branch on the advertising state. `Lqv` creates `Lxr` and unlocks the mutex; the state-dependent update and layout operate on that existing view. `Lxv$b` is also AdsState's original initial state. The later predicate call inside AdManager occurs after the view mutex was acquired/released. Consequently the changed Boolean does not itself remove the factory/unlock operation in this traced Compose path.

The only direct DEX reader of the synchronous predicate held in `Ldw.d` is the ad layout: it calls the predicate in `Lxv$c` state, after finding an existing `adView` measurable. A false gate can lead `Lov` to evaluate its fallback lazy; the factory creates another simple `Ltq` or null. No claim is made that every dependency-provider reachable from that factory is side-effect-free.

## Web-map configuration and null handling

`Lcd8.invoke` is a synchronous DTO mapper. Its changed null path returns the existing `AdsDisabled` singleton, whose initializer only constructs and stores the object. Its changed enabled field selects the same existing disabled path.

`Lkf8.C0` still converts the initial DTO, creates a state holder and launches the source-flow subscription. `Lnd8` and `Lmd8$a` still map and publish subsequent values. All direct DEX references to the concrete `T0` field are its constructor assignment and getter; the only typed getter consumer found is `Lkbf`. That consumer reads the current value and adds `hide_ads=1` for the disabled state. It does not await an initial nonnull configuration or an advertising callback. Constant mapped values can suppress redundant StateFlow emissions, but no startup waiter for those emissions was found on this typed path.

## Concrete startup barrier

Splash chooses its next activity, then `Lwgl$a` waits for the application's startup StateFlow before `Lwgl$a$a` calls `startActivity`. A separate startup orchestrator visits tasks and its `Lr7m` ready marker calls `Lroe.a → Lak1.a`, setting that flow to true. Earlier task groups include configuration preload, credentials, Metrica, Varioqub, user-ID setup and VPN callback registration. The advertising state holder and this startup state holder are different objects.

This identifies a concrete navigation barrier for differential diagnosis. It does not prove that the observed process is suspended there: a coroutine/task trace or discriminating runtime variant is still needed. The advertising-method audit cannot turn the observed Splash hang into a runtime pass.

## Resource-name cross-check

For the separately reported ARSC rename of `space_design_fav_сancel` to `string_0x7f1306bc`, all 4 original DEX files contain zero occurrences of the Cyrillic spelling, its ASCII spelling, or the `space_design_fav_` prefix. There are 35 callers of `Resources.getIdentifier`; none contains the old resource-name literal. A direct literal lookup of that name is therefore not supported by the DEX evidence. Computed/external names and native lookups remain outside this check, and no connection to Splash is asserted.

## Evidence and bounds

The companion JSON contains the original APK hash, both distinct output hashes, the existing serialized-method comparison, exact canonical method hashes for each conclusion. The larger private report also retains canonical disassembly. This static audit changed no APK or SDK code and performed no new Android execution. It records evidence for the separate startup probe.

Full private audit JSON SHA-256: `6c74630f3a743decb6a9756d621627d309dbde34f1b12588cac63c3d1f86c42d`.

Public compact evidence: [weather-ad-gates-consumer-audit.json](weather-ad-gates-consumer-audit.json).
