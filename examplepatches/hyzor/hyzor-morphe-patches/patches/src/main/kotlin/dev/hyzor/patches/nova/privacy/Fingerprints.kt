/*
 * Copyright 2026 springfurst
 * https://github.com/springfurst/morphe-patches
 *
 * Ported from the Nova Launcher 8.9.7 privacy patches in springfurst/morphe-patches (GPLv3)
 * and re-resolved for 9.0.9.
 */

package dev.hyzor.patches.nova.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * `wf0.b.c(Context, Z, Lwf0/a;, Z)V` — the Amplitude initialiser.
 *
 * Anchor: the Amplitude API key literal, which occurs exactly once in the APK and only inside
 * this method. The upstream 8.9.7 fingerprint also pinned the parameter list
 * (`Context, Z, Lux/a;`); 9.0.1 moved the obfuscated variant type from `ux/a` to `ix/a`,
 * 9.0.5 moved the holder from `ix/b` to `tx/b` with the type now `tx/a`, 9.0.7 moved the
 * holder to `u00/c` with a trailing `Z`, and 9.0.8 moved it to `wf0/b`, where 9.0.9 keeps it (classes5.dex; the
 * `Amplitude` instance field is now `wf0.b.b`, and the variant type is `wf0/a`). The parameter
 * list is deliberately left free and only the return type is pinned. An early return leaves
 * `wf0.b.b` (the `Amplitude` instance) null — every static wrapper on `wf0/b` null-checks that
 * field.
 */
object AmplitudeInitFingerprint : Fingerprint(
    strings = listOf("695bd40ef9ffbd57cae4c31d645e4a3d"),
    returnType = "V",
)

/**
 * `rj0.b.a(JJ[BLkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;` — the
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
 * 9.0.5 moved the class from `x00/b` in `classes.dex` to `i10/b` in `classes5.dex`, 9.0.7
 * moved it to `o40/b`, and 9.0.8 to `rj0/b` (still `classes5.dex`, unchanged in 9.0.9); only the string is pinned,
 * so the shard does not matter to the matcher.
 */
object NovalyticsRawUploadFingerprint : Fingerprint(
    strings = listOf("https://api.novalauncher.com/stats/rawDataLog/%016x/%d"),
    returnType = "Ljava/lang/Object;",
)

/**
 * `sx0.p0.b(Activity)V` — starts the Novalytics recorder, which logs app launches, screen changes and Wi-Fi changes into
 * the batches that [NovalyticsRawUploadFingerprint] would upload.
 *
 * Anchor: these two calls, in this order, in a method that takes only an `Activity`. It empties the event queue, then
 * checks the permissions each of its event sources asks for.
 */
object NovalyticsRecorderStartFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    filters = listOf(
        methodCall(definingClass = "Lkotlin/collections/ArrayDeque;", name = "clear"),
        methodCall(name = "checkCallingPermission"),
    ),
)

/**
 * `bf0.d.a()Lbf0/n;` — the ad-mediation configuration fetch (`AdUnitMappingFetcher`).
 *
 * Anchor: the `mediationconfig.json` URL, unique in the APK. The only caller skips caching
 * when the result is null, so returning null makes the fetch a no-op without any further
 * patch.
 *
 * Every release moves the obfuscated types (`ox/d` returning `ox/n` upstream, `xw/c` returning
 * `xw/m` in 9.0.1-9.0.2, `yw/c` returning `yw/l` in 9.0.5, `zz/c` returning `zz/m` in 9.0.7,
 * `bf0/d` returning `bf0/n` in 9.0.8 and 9.0.9), so only the string is pinned.
 */
object MediationConfigFingerprint : Fingerprint(
    strings = listOf("https://api.novalauncher.com/mediationconfig.json"),
)

/**
 * `vm.e0.R(Context)Z` — "is analytics consent **not** granted?".
 *
 * The polarity matters, and it flipped in 9.0.5. Up to 9.0.2 the app had a single consent
 * predicate (`q0.t.i(Context)Z`) that returned *true* when collection was allowed, and the
 * patch forced it to `false`. 9.0.5 inverted it to this "consent missing" predicate and
 * inlined the positive form at its collection sites. 9.0.7 factored the positive form into a
 * sibling, and later releases keep that layout with new names: `vm.e0.D(Context)Z` is
 * `optIn && !R(ctx)`, and every collection site calls `D()` — the applier `F(Context)`,
 * `NovaApplication.onCreate` (GA4 client creation, twice), `NovaLauncher.onStart` (the
 * reporting flag) and `xe0.u.a` (the Amplitude initialiser's enable argument). `R()` itself
 * is called by `D()`, `c0(Context)` and `ve0/m0.run()`.
 *
 * `R()` switches on the consent-region enum `oj0/i` (`Loj0/l;c(Context)`):
 *
 *   - `UNKNOWN` (ordinal 0) returns `true` — the region is not determined yet;
 *   - `KOREA` (ordinal 1) reads the `korea_analytics_consent` preferences: while they are
 *     `!defaulted && !answered` it returns `true`, otherwise it returns `!optIn`, where
 *     `optIn` is the raw preference `Pref3.j()` → `Ljj0/r2;l()` (a `Boolean` object);
 *   - `NOT_KOREA` (ordinal 2) returns `false`.
 *
 * That is 9.0.5's `!g || (i && !optIn)` with the region pair folded into the enum and the
 * Korea answered-defaulted gate folded into the Korea branch. Forcing `R()` to `true` makes
 * `D()` permanently `false`, so the applier `F(Context)` writes its own declined state:
 * GA4 off (`xg0.c`'s `FirebaseAnalytics` client through `zzez.F(Boolean)`), Crashlytics off
 * (`Lno/c;c(Z)`, which persists `firebase_crashlytics_collection_enabled`),
 * `Amplitude.setOptOut(true)` via `Lwf0/b;d(Z)`, the `w60/r` reporting flag off, and the
 * session-replay initialiser skipped. The dialog gate `E(Context)` additionally requires the
 * preferences to be `defaulted && !answered`, which never holds outside the Korea flow, as
 * with 9.0.5's `D0()`.
 *
 * Uniqueness: exactly one method in the APK is `public static (Context)Z` and performs, in
 * order, the region enum's `ordinal()` dispatch, the `korea_analytics_consent` lookup and the
 * `Boolean.booleanValue()` unboxing of the raw opt-in preference. `D()` has the preference
 * read but neither of the other two; `E()` has the `korea_analytics_consent` string and the
 * `Pref3.j()` read but calls `Loj0/l;k(Context)` instead of dispatching on the region enum and
 * writes the preference instead of unboxing it. The filters keep the body's own order, because
 * Morphe matches the list as an ordered subsequence.
 *
 * The filters anchor only on the string literal and JDK methods (`java.lang.Enum.ordinal`,
 * `java.lang.Boolean.booleanValue`), never on the app's obfuscated `oj0/l` region helper or
 * `Pref3` preference descriptor: the 9.0.8 source pin on those names failed on other
 * 9.0.8 builds with a different obfuscation mapping (issue #174).
 */
object ConsentNotGrantedFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Enum;", name = "ordinal"),
        string("korea_analytics_consent"),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue"),
    ),
)
