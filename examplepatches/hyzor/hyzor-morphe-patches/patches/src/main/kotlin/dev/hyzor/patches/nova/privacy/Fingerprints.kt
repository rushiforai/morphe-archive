/*
 * Copyright 2026 springfurst
 * https://github.com/springfurst/morphe-patches
 *
 * Ported from the Nova Launcher 8.9.7 privacy patches in springfurst/morphe-patches (GPLv3)
 * and re-resolved for 9.0.5.
 */

package dev.hyzor.patches.nova.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * `tx.b.b(Context, Z, Ltx/a;)V` — the Amplitude initialiser.
 *
 * Anchor: the Amplitude API key literal, which occurs exactly once in the APK and only inside
 * this method. The upstream 8.9.7 fingerprint also pinned the parameter list
 * (`Context, Z, Lux/a;`); 9.0.1 moved the obfuscated variant type from `ux/a` to `ix/a` and
 * 9.0.5 moved the holder from `ix/b` to `tx/b` with the type now `tx/a`, so the parameter list
 * is deliberately left free and only the return type is pinned. The method is the last call in
 * `NovaApplication.onCreate`, and an early return leaves `tx.b.b` (the `Amplitude` instance)
 * null — every static wrapper on `tx.b` null-checks that field.
 */
object AmplitudeInitFingerprint : Fingerprint(
    strings = listOf("695bd40ef9ffbd57cae4c31d645e4a3d"),
    returnType = "V",
)

/**
 * `i10.b.a(JJ[BLkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;` — the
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
 * 9.0.5 moved the class from `x00/b` in `classes.dex` to `i10/b` in `classes5.dex`; only the
 * string is pinned, so the shard does not matter to the matcher.
 */
object NovalyticsRawUploadFingerprint : Fingerprint(
    strings = listOf("https://api.novalauncher.com/stats/rawDataLog/%016x/%d"),
    returnType = "Ljava/lang/Object;",
)

/**
 * `yw.c.a()Lyw/l;` — the ad-mediation configuration fetch (`AdUnitMappingFetcher`).
 *
 * Anchor: the `mediationconfig.json` URL, unique in the APK. The only caller is
 * `b10.f`, which logs a failure and skips caching when the result is null, so returning null
 * makes the fetch a no-op without any further patch.
 *
 * Every release moves the obfuscated types (`ox/d` returning `ox/n` upstream, `xw/c` returning
 * `xw/m` in 9.0.1-9.0.2, `yw/c` returning `yw/l` in 9.0.5), so only the string is pinned.
 */
object MediationConfigFingerprint : Fingerprint(
    strings = listOf("https://api.novalauncher.com/mediationconfig.json"),
)

/**
 * `db.t.k0(Context)Z` — "is analytics consent **not** granted?".
 *
 * The polarity is worth stating twice, because it flipped in 9.0.5. Up to 9.0.2 the app had a
 * single consent predicate (`q0.t.i(Context)Z`) that returned *true* when collection was
 * allowed, and the patch forced it to `false`. 9.0.5 has no such method: each site re-derives
 * consent inline instead — `NovaApplication.onCreate` creates the GA4 client only when
 * `optIn && g(ctx) && i(ctx)`, `NovaLauncher.onStart` sets the reporting flag from
 * `optIn && g(ctx)`, and the applier `db.t.r(Context)` — the only caller of `k0` in the
 * collection path — computes `optIn && !k0(ctx)`. `k0()` is therefore the predicate that
 * returns *true* when the user has **not** consented:
 *
 *   - `f10.p.g(Context)Z` is "the consent region is determined",
 *   - `f10.p.i(Context)Z` is "the region is Korea" (the Play policy region that requires an
 *     explicit in-app answer),
 *   - `Pref3.j().l()` is the raw analytics opt-in preference.
 *
 * `k0()` is `!g || (i && !optIn)`, i.e. "region unknown, or Korea without an answer". Forcing
 * it to `true` makes `db.t.r(Context)` apply the app's own declined state: `zzq(false)` on
 * GA4, `setCrashlyticsCollectionEnabled(false)`, `Amplitude.setOptOut(true)`, the `so.s`
 * reporting flag off, and the session-replay initialiser skipped. Its other caller,
 * `db.t.D0(Context)`, only decides whether to show the Korean consent dialog, and additionally
 * requires the `korea_analytics_consent` preferences to be `defaulted && !answered`, which is
 * never the case outside that flow.
 *
 * Uniqueness: exactly one method in the APK is `public static (Context)Z` and calls all three
 * of `Pref3.j()`, `f10.p.g()` and `f10.p.i()`. The two sibling methods on `db.t` are `r()`
 * (void, the applier) and `D0()` (which calls `k0()`, not the region helpers).
 *
 * The filters keep the body's own order — `g()`, `i()`, then the preference read — because
 * Morphe matches the list as an ordered subsequence.
 */
object ConsentNotGrantedFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(definingClass = "Lf10/p;", name = "g"),
        methodCall(definingClass = "Lf10/p;", name = "i"),
        methodCall(definingClass = "Lcom/teslacoilsw/launcher/preferences/Pref3;", name = "j"),
    ),
)
