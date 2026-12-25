package arpit.morphe.patches.mifitness.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches `LFirebaseAnalytics;->report(Ljava/lang/String;Ljava/util/Map;)V`
 * (`classes6/FirebaseAnalytics.smali`, smali line 340).
 *
 * The app's Firebase facade is the single call site of the SDK `logEvent` in the APK
 * (line 548) and the varargs `report(OneTrackStatBean, [Object])` overload delegates
 * to it (line 334), so an early return silences every app analytics event.
 *
 * Verified filter order: `"track:eventName = "` string at line 385, then the
 * `Lcom/google/firebase/analytics/FirebaseAnalytics;->logEvent` call at line 548.
 * Both literals/anchors are unique in all 12 DEX files; the method signature is
 * `public final (String, Map)V` (the sibling varargs overload carries ACC_VARARGS).
 */
object FirebaseAnalyticsReportFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
    filters = listOf(
        string("track:eventName = "),
        methodCall(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "logEvent",
        ),
    ),
)

/**
 * Matches `LFirebaseAnalytics;->init()V` (`classes6/FirebaseAnalytics.smali`, line 276).
 *
 * `init()` calls the private `initFirebase()` (which calls
 * `FirebaseApp.initializeApp` at line 232 and
 * `FirebaseAnalytics.setAnalyticsCollectionEnabled(true)` at line 255) and registers a
 * `PreferenceSupport` change listener (line 287) that calls `initFirebase()` again when
 * the privacy key changes. Returning early stops both the explicit analytics init and
 * the privacy-change listener. FCM push is unaffected: `PushUtils.ensureFirebaseInitialized`
 * (`classes11/.../PushUtils.smali:203`) still calls `FirebaseApp.initializeApp`.
 *
 * Verified filter order: `LFirebaseAnalytics;->initFirebase` call at line 279, then
 * `Lcom/xiaomi/fitness/cache/sp/PreferenceSupport;->
 * registerOnSharedPreferenceChangeListener` at line 287. Access flags PUBLIC FINAL,
 * zero parameters, return V (the sibling `init$lambda$0` is private static with
 * parameters).
 */
object FirebaseAnalyticsInitFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "LFirebaseAnalytics;",
            name = "initFirebase",
        ),
        methodCall(
            definingClass = "Lcom/xiaomi/fitness/cache/sp/PreferenceSupport;",
            name = "registerOnSharedPreferenceChangeListener",
        ),
    ),
)

/**
 * Matches `LFirebaseAnalytics;->setCommonProperty()V`
 * (`classes6/FirebaseAnalytics.smali`, line 555).
 *
 * Uploads health/demographic user properties (gender, age, BMI, wearable info,
 * membership, AB-test ids from `GetCommonPropertMap.getCommonPropert()`) through the
 * SDK `FirebaseAnalytics.setUserProperty`, the only `setUserProperty` call site in the
 * APK (line 628). Early return stops that PII property upload.
 *
 * Verified filter order: `GetCommonPropertMap.getCommonPropert()` call at line 575,
 * then `FirebaseAnalytics.setUserProperty` at line 628.
 */
object FirebaseAnalyticsSetCommonPropertyFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/xiaomi/fitness/statistics/GetCommonPropertMap;",
            name = "getCommonPropert",
        ),
        methodCall(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "setUserProperty",
        ),
    ),
)

/**
 * Matches `Lcom/xiaomi/onetrack/OneTrack;->isDisable()Z`
 * (`classes2/com/xiaomi/onetrack/OneTrack.smali`, line 89).
 *
 * `OneTrack` is the Xiaomi OneTrack SDK's public entry point (SDK 2.0.3, non-obfuscated
 * class/method names). Its `isDisable()` reads the private static global flag and is
 * consulted by the SDK upload paths (`api/aj`, `api/al`, `util/q`), so forcing it
 * `true` stops OneTrack data uploads for every consumer (wearable-core wrappers,
 * account SDK, market watch SDK, direct OneTrack tracks).
 *
 * Verified body: `.registers 1`, `sget-boolean v0, Lcom/xiaomi/onetrack/OneTrack;->a:Z`
 * at line 92, `return v0` at line 94.
 */
object OneTrackIsDisableFingerprint : Fingerprint(
    definingClass = "Lcom/xiaomi/onetrack/OneTrack;",
    name = "isDisable",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.SGET_BOOLEAN),
    ),
)

/**
 * Matches `Lcom/xiaomi/wearable/onetrack/DfxTrack;->initOneTrack(Landroid/content/Context;)V`
 * (`classes12/com/xiaomi/wearable/onetrack/DfxTrack.smali`, line 138).
 *
 * Skips creating the DFX OneTrack instance (`31000402318`, event `"miwear_dfx_mix"`),
 * which stops DFX events and the `DfxLogUploadProcessor` FDS archive uploads (both gate
 * on `DfxTrack.isInitialized()`, only set inside `initOneTrack`). The caller
 * `DfxTrack.init(Context, Logger)` is deliberately NOT patched: it must still store
 * `logger` at line 295 because `reportDfxEvent`/`reportDfxEventFromFirmware` dereference
 * `logger` before checking `isInitialized` and would throw a Kotlin uninitialized
 * property exception. With only `initOneTrack` no-oped, `logger` stays set and those
 * methods log/skip safely.
 *
 * Verified filter order: `"initOneTrack()"` string at line 182, then `"31000402318"` at
 * line 192. The latter literal is unique to this method in the APK.
 */
object DfxTrackInitOneTrackFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("initOneTrack()"),
        string("31000402318"),
    ),
)

/**
 * Matches `Lcom/xiaomi/wearable/onetrack/MiWearTrack;->init(Landroid/content/Context;)V`
 * (`classes12/com/xiaomi/wearable/onetrack/MiWearTrack.smali`, line 225).
 *
 * Optional low-risk hardening for the `miwear-core` OneTrack wrapper: `init` only calls
 * `checkOneTrackDependency()` and then `initOneTrack(p1)`, which registers the OneTrack
 * crash hook, creates the SDK `OneTrack` instance (`31000402645`) and sets
 * `isOneTrackInit`. `reportEvent` returns immediately while `isOneTrackInit` is false
 * (line 306), so skipping `init` is safe and avoids the wrapper's SDK instance/XCrash
 * hook side effects on top of the global `OneTrack.isDisable()` guard. Does not patch
 * `reportEvent` or `MiWearCoreClient.init`.
 *
 * Verified body: `.method public final init(Landroid/content/Context;)V`, `.registers 3`;
 * filter order `"app"` (line 232) -> `checkOneTrackDependency` (line 236) ->
 * `initOneTrack` (line 242).
 */
object MiWearTrackInitFingerprint : Fingerprint(
    definingClass = "Lcom/xiaomi/wearable/onetrack/MiWearTrack;",
    name = "init",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("app"),
        methodCall(
            definingClass = "Lcom/xiaomi/wearable/onetrack/MiWearTrack;",
            name = "checkOneTrackDependency",
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Lcom/xiaomi/wearable/onetrack/MiWearTrack;",
            name = "initOneTrack",
            returnType = "V",
        ),
    ),
)

/**
 * Matches `Lcom/xiaomi/fitness/exception/ExceptionCapture;->
 * initExceptionMonitor(Landroid/content/Context;)V`
 * (`classes10/com/xiaomi/fitness/exception/ExceptionCapture.smali`, line 452).
 *
 * This is the only manual Sentry initialization call site (from `FitnessApp.onCreate`,
 * `classes9/.../FitnessApp.smali:252`); Sentry auto-init is already disabled by the
 * manifest meta-data `io.sentry.auto-init=false`. It configures `sendDefaultPii=true`,
 * ANR/uncaught handlers and the cn/sg DSNs. Returning early leaves the Sentry hub
 * uninitialized, so the capture helpers become no-ops.
 *
 * Verified filter order: `"initExceptionMonitor  start"` (two spaces) at line 463, cn
 * DSN at line 471, sg DSN at line 479. Both DSN strings are unique to this method.
 */
object SentryInitExceptionMonitorFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("initExceptionMonitor  start"),
        string("https://01b17ab2b97b4480bdb8518165ef96b4@sentry.d.xiaomi.net/1538"),
        string("https://8806568a39b04933b83d4aef46fb2167@alisgp-sentry.d.xiaomi.net/31"),
    ),
)
