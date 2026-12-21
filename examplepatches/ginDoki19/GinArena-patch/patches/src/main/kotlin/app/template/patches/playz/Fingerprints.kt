package app.template.patches.playz

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal const val PLAYZ_DATA_HELPER_CLASS = "Led/f;"
internal const val PLAYZ_CONFIG_CLASS = "Lyc/a;"
internal const val PLAYZ_APPLICATION_CLASS = "Lcom/playz/tv/app/ProApplication;"
internal const val PLAYZ_TELEGRAM_DIALOG_CLASS = "Lsc/m;"
internal const val PLAYZ_PX_CLASS = "Lcom/playz/tv/utils/Px;"

/**
 * Matches `Px.<clinit>()V`, whose stock body loads `libnative-lib.so`.
 */
internal object PlayZPxClinitFingerprint : Fingerprint(
    definingClass = PLAYZ_PX_CLASS,
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("native-lib"),
    ),
)

/**
 * Matches the native declaration `Px.check(Context)V`. The native implementation performs the
 * signer-certificate self-test that aborts a Morphe-re-signed build in `ProApplication.onCreate`.
 */
internal object PlayZPxCheckFingerprint : Fingerprint(
    definingClass = PLAYZ_PX_CLASS,
    name = "check",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Matches the native declaration `Px.app(Context, String)[B`. The native implementation is the
 * signer-pinned response decoder called by `q4.a0.j` before its Java AES fallbacks.
 */
internal object PlayZPxAppFingerprint : Fingerprint(
    definingClass = PLAYZ_PX_CLASS,
    name = "app",
    returnType = "[B",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
    ),
)

// PlayZ 2.6 nativised `ed.f.v` (the app.txt parser this file used to fingerprint) and
// `SplashActivity.onCreate` into `libmvprotect.so`, so PlayZParseAppConfigFingerprint and
// PlayZSplashOnCreateFingerprint were retired. The sanitising work now anchors on the two
// Java call sites of the parser instead — see the config-response fingerprints below.

/**
 * Matches `nc/n.b(String, Z)V`, PlayerActivity's config-response handler: it parses the
 * fetched `app.txt` array and calls the central parser `ed.f.v` exactly once. The parser
 * body is native in 2.6, so the patch edits this Java call site instead.
 */
internal object PlayZNcConfigResponseFingerprint : Fingerprint(
    definingClass = "Lnc/n;",
    name = "b",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Z",
    ),
    filters = listOf(
        methodCall(
            definingClass = PLAYZ_DATA_HELPER_CLASS,
            name = "v",
        ),
    ),
)

/**
 * Matches `ac/g.b(String, Z)V`, SplashActivity's config-response handler: same shape as
 * [PlayZNcConfigResponseFingerprint], one `ed.f.v` call, stored on `SplashActivity.h0`.
 */
internal object PlayZSplashConfigResponseFingerprint : Fingerprint(
    definingClass = "Lac/g;",
    name = "b",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Z",
    ),
    filters = listOf(
        methodCall(
            definingClass = PLAYZ_DATA_HELPER_CLASS,
            name = "v",
        ),
    ),
)

/**
 * Matches `ed.f.z(Context)V`, the timed external/support popunder trigger that starts
 * `CustomBrowserActivity` with `external_ad_url` after repeated player opens.
 */
internal object PlayZLaunchExternalAdFingerprint : Fingerprint(
    definingClass = PLAYZ_DATA_HELPER_CLASS,
    name = "z",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("tv_external_ad_enabled"),
        string("external_ad_enabled"),
        string("external_ad_repeat_after"),
        string("player_called"),
        string("support_ad_clicked"),
        string("external_ad_url"),
    ),
)

/**
 * Matches `sc.m.a(Context, String)V`, the helper that shows the `dialog_telegram` promo dialog
 * when the `tg_dialog` preference allows it.
 */
internal object PlayZTelegramDialogFingerprint : Fingerprint(
    definingClass = PLAYZ_TELEGRAM_DIALOG_CLASS,
    name = "a",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        string("DataPreferences"),
        string("tg_dialog"),
        string("is_tv"),
    ),
)

// ============================================================================
// Push notifications
// ============================================================================

/**
 * Matches `com.playz.tv.firebase.PushService.c(RemoteMessage)V`, the FCM receive handler that
 * builds the system notification.
 *
 * Anchored on the two payload keys it reads out of `RemoteMessage.getData()` (`title`/`body`)
 * and the management call that posts the result. The parameter type is deliberately not fixed:
 * the library's `RemoteMessage` lives in an obfuscated package (`Lub/n;` in the old build) that moves
 * whenever Firebase is upgraded, and the keys do not. Exactly one method in the APK carries all
 * four filters, which is the FirebaseMessagingService override, so this cannot drift onto a
 * different handler.
 */
internal object PlayZPushMessageFingerprint : Fingerprint(
    definingClass = "Lcom/playz/tv/firebase/PushService;",
    name = "c",
    returnType = "V",
    filters = listOf(
        string("body"),
        string("title"),
        string("imgUrl"),
        methodCall(
            definingClass = "Landroid/app/NotificationManager;",
            name = "notify",
        ),
    ),
)

/**
 * Matches `PushService.d()V`, the `onNewToken` override that registers the device with Firebase.
 *
 * Nothing starts this service once the manifest half removes it, so in a patched build the body
 * is unreachable; it is blanked so the dex half does not depend on the manifest half.
 */
internal object PlayZPushTokenFingerprint : Fingerprint(
    definingClass = "Lcom/playz/tv/firebase/PushService;",
    name = "d",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Matches `za/q.uncaughtException(Thread, Throwable)V` — Crashlytics' process-wide
 * uncaught-exception handler and the only such handler the patched build installs.
 *
 * On a failed launch the handler runs silently (its own logging is gated behind
 * `Log.isLoggable` and always passes a null throwable), so logcat shows only
 * "exited cleanly (173)" with no FATAL line. The patch inserts an unconditional
 * `Log.e("PlayZCrash", "uncaught", throwable)` as the first instructions so the next
 * capture names the real startup failure.
 */
internal object PlayZCrashHandlerFingerprint : Fingerprint(
    definingClass = "Lza/q;",
    name = "uncaughtException",
    returnType = "V",
    parameters = listOf("Ljava/lang/Thread;", "Ljava/lang/Throwable;"),
)
