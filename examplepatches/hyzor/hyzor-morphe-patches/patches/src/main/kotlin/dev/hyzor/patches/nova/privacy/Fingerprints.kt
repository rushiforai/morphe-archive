/*
 * Copyright 2026 springfurst
 * https://github.com/springfurst/morphe-patches
 *
 * Ported from the Nova Launcher 8.9.7 privacy patches in springfurst/morphe-patches (GPLv3)
 * and re-resolved for 9.0.7.
 */

package dev.hyzor.patches.nova.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * `u00.c.b(Context, Z, Lu00/b;, Z)V` — the Amplitude initialiser.
 *
 * Anchor: the Amplitude API key literal, which occurs exactly once in the APK and only inside
 * this method. The upstream 8.9.7 fingerprint also pinned the parameter list
 * (`Context, Z, Lux/a;`); 9.0.1 moved the obfuscated variant type from `ux/a` to `ix/a`,
 * 9.0.5 moved the holder from `ix/b` to `tx/b` with the type now `tx/a`, and 9.0.7 moved the
 * holder to `u00/c` (the `Amplitude` instance field is now `u00.c.b`) and gained a trailing
 * `Z` parameter. The parameter list is deliberately left free and only the return type is
 * pinned. An early return leaves `u00.c.b` (the `Amplitude` instance) null — every static
 * wrapper on `u00/c` null-checks that field.
 */
object AmplitudeInitFingerprint : Fingerprint(
    strings = listOf("695bd40ef9ffbd57cae4c31d645e4a3d"),
    returnType = "V",
)

/**
 * `o40.b.a(JJ[BLkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;` — the
 * Novalytics raw-data upload (a Kotlin `suspend` function).
 *
 * Anchor: the `rawDataLog` URL format string, unique in the APK. The method builds that URL,
 * POSTs the raw metrics blob and returns whether the response was HTTP 200/204.
 *
 * Note the polarity of the return value: `SubmitRawDataLogWork` deletes the local batch when
 * the result is `true` and schedules a WorkManager retry when it is `false`. So the patch
 * returns `true` — the batch is discarded, never uploaded, and nothing retries. (The 8.9.7
 * upstream patch returned `false` and documented it as "report failure so local files are
 * discarded"; on 9.0.1 that value would loop the worker instead.)
 *
 * 9.0.5 moved the class from `x00/b` in `classes.dex` to `i10/b` in `classes5.dex`, and 9.0.7
 * moved it again to `o40/b` in `classes5.dex`; only the string is pinned, so the shard does
 * not matter to the matcher.
 */
object NovalyticsRawUploadFingerprint : Fingerprint(
    strings = listOf("https://api.novalauncher.com/stats/rawDataLog/%016x/%d"),
    returnType = "Ljava/lang/Object;",
)

/**
 * `zz.c.a()Lzz/m;` — the ad-mediation configuration fetch (`AdUnitMappingFetcher`).
 *
 * Anchor: the `mediationconfig.json` URL, unique in the APK. The only caller is
 * `p00/c.invokeSuspend`, which skips caching when the result is null, so returning null
 * makes the fetch a no-op without any further patch.
 *
 * Every release moves the obfuscated types (`ox/d` returning `ox/n` upstream, `xw/c` returning
 * `xw/m` in 9.0.1-9.0.2, `yw/c` returning `yw/l` in 9.0.5, `zz/c` returning `zz/m` in 9.0.7),
 * so only the string is pinned.
 */
object MediationConfigFingerprint : Fingerprint(
    strings = listOf("https://api.novalauncher.com/mediationconfig.json"),
)

/**
 * `g40.x2.k0(Context)Z` — "is analytics consent **not** granted?".
 *
 * The polarity matters, and it flipped in 9.0.5. Up to 9.0.2 the app had a single consent
 * predicate (`q0.t.i(Context)Z`) that returned *true* when collection was allowed, and the
 * patch forced it to `false`. 9.0.5 inverted it to this "consent missing" predicate and
 * inlined the positive form at its collection sites. 9.0.7 keeps the inverted predicate but
 * factors the positive form into a sibling: `l(Context)Z` is `optIn && !k0(ctx)`, and every
 * collection site now calls `l()` — the applier `m(Context)`, `NovaApplication.onCreate`
 * (GA4 client creation, twice), `NovaLauncher.onStart` (the reporting flag) and `vz/w.a`
 * (the Amplitude initialiser's enable argument). `k0()` itself has only two callers, both in
 * `g40/x2`: `l()` and the dialog gate `u0()`.
 *
 * `k0()` switches on the consent-region enum `l40/i` (`Ll40/m;c(Context)`):
 *
 *   - `UNKNOWN` (ordinal 0) returns `true` — the region is not determined yet;
 *   - `KOREA` (ordinal 1) reads the `korea_analytics_consent` preferences: while they are
 *     `!defaulted && !answered` it returns `true`, otherwise it returns `!optIn`, where
 *     `optIn` is the raw preference `Pref3.j()` → `Lg40/s2;k()` (a `Boolean` object);
 *   - `NOT_KOREA` (ordinal 2) returns `false`.
 *
 * That is 9.0.5's `!g || (i && !optIn)` with the region pair folded into the enum and the
 * Korea answered-defaulted gate folded into the Korea branch. Forcing `k0()` to `true` makes
 * `l()` permanently `false`, so the applier `m(Context)` writes its own declined state:
 * GA4 off (`FirebaseAnalytics;a(Z)`), Crashlytics off (`Lio/c;c(Z)`, which persists
 * `firebase_crashlytics_collection_enabled`), `Amplitude.setOptOut(true)` via `Lu00/c;c(Z)`,
 * the `sr/s` reporting flag off, and the session-replay initialiser skipped. The dialog gate
 * `u0(Context)` additionally requires the preferences to be `defaulted && !answered`, which
 * never holds outside the Korea flow, exactly as with 9.0.5's `D0()`.
 *
 * Uniqueness: exactly one method in the APK is `public static (Context)Z` and performs, in
 * order, the region call `Ll40/m;c(...)`, the `korea_analytics_consent` lookup and the
 * `Pref3;j()` read. `l()` has the preference read but neither of the other two; `u0()` has
 * the string but neither call. The filters keep the body's own order, because Morphe matches
 * the list as an ordered subsequence.
 */
object ConsentNotGrantedFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(definingClass = "Ll40/m;", name = "c"),
        string("korea_analytics_consent"),
        methodCall(definingClass = "Lcom/teslacoilsw/launcher/preferences/Pref3;", name = "j"),
    ),
)
