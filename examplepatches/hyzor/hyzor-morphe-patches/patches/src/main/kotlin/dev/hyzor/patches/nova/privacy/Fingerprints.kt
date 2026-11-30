/*
 * Copyright 2026 springfurst
 * https://github.com/springfurst/morphe-patches
 *
 * Ported from the Nova Launcher 8.9.7 privacy patches in springfurst/morphe-patches (GPLv3)
 * and re-resolved for 9.0.2.
 */

package dev.hyzor.patches.nova.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * `ix.b.b(Context, Z, Lix/a;)V` — the Amplitude initialiser.
 *
 * Anchor: the Amplitude API key literal, which occurs exactly once in the APK and only inside
 * this method. The upstream 8.9.7 fingerprint also pinned the parameter list
 * (`Context, Z, Lux/a;`); 9.0.1 moved the obfuscated variant type from `ux/a` to `ix/a`, so the
 * parameter list is deliberately left free and only the return type is pinned. The method is
 * the last call in `NovaApplication.onCreate`, and an early return leaves `ix.b.b` (the
 * `Amplitude` instance) null — every static wrapper on `ix.b` null-checks that field.
 */
object AmplitudeInitFingerprint : Fingerprint(
    strings = listOf("695bd40ef9ffbd57cae4c31d645e4a3d"),
    returnType = "V",
)

/**
 * `x00.b.a(JJ[BLkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;` — the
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
 */
object NovalyticsRawUploadFingerprint : Fingerprint(
    strings = listOf("https://api.novalauncher.com/stats/rawDataLog/%016x/%d"),
    returnType = "Ljava/lang/Object;",
)

/**
 * `xw.c.a()Lxw/m;` — the ad-mediation configuration fetch (`AdUnitMappingFetcher`).
 *
 * Anchor: the `mediationconfig.json` URL, unique in the APK. The only caller is
 * `b10.f`, which logs a failure and skips caching when the result is null, so returning null
 * makes the fetch a no-op without any further patch.
 *
 * 9.0.1 moved the obfuscated types (`ox/d` returning `ox/n` upstream, `xw/c` returning `xw/m`
 * here), so only the string is pinned.
 */
object MediationConfigFingerprint : Fingerprint(
    strings = listOf("https://api.novalauncher.com/mediationconfig.json"),
)

/**
 * `q0.t.i(Context)Z` — "is analytics collection consented?".
 *
 * It reads the opt-in preference (`Pref3.j().k()`) and then requires `q0.t.w(Context)` to be
 * false — i.e. consented and not opted out. That one boolean is the whole runtime switch:
 *
 *   - `NovaApplication.onCreate` gates the Firebase block on it, which is what calls
 *     `Analytics.zzq(TRUE)` and `setCrashlyticsCollectionEnabled`. The stock manifest already
 *     ships `firebase_analytics_collection_enabled`, `firebase_crashlytics_collection_enabled`
 *     and `google_analytics_adid_collection_enabled` as `false`, so this method is exactly the
 *     "runtime re-enable" the privacy request names.
 *   - the same `onCreate` passes it as the enable flag of the Amplitude initialiser.
 *   - `q0.t.k(Context)` applies it: collection flags, `Amplitude.setOptOut(!consent)`, and the
 *     `ix.k.c()` session-replay/config path.
 *   - `NovaLauncher.onStart` copies it into the reporting flag, which short-circuits the
 *     metrics-reporting path.
 *
 * Forcing it to `false` therefore restores the app's own "do not collect" default at all four
 * call sites with one hook. All four are telemetry consumers; none drives UI state.
 *
 * Uniqueness: `q0.t.A(Context)Z` (the Korean consent-dialog check) also calls `w()`, so the
 * filters pin this method by requiring the `Pref3.j()` preference read as well. Exactly one
 * method in the APK calls both. 9.0.2 renamed the holder (`q0.d` -> `q0.t`) and the two
 * methods (`h` -> `i`, `s` -> `w`) but kept the shape, so this is the only re-resolution the
 * consent hook needed.
 */
object AnalyticsConsentFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/teslacoilsw/launcher/preferences/Pref3;", name = "j"),
        methodCall(definingClass = "Lq0/t;", name = "w"),
    ),
)
