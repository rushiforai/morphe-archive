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

// The supplied 2.6 APK keeps `Led/f.v` and SplashActivity lifecycle code in DEX. Config
// sanitation is anchored at the two response handlers so required JSON fields can be retained.

/**
 * Matches `nc/n.b(String, Z)V`, PlayerActivity's config-response handler: it parses the
 * fetched `app.txt` array and calls the central parser `ed.f.v` exactly once.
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

/** The RootBeer gate used by the generic request wrapper; false permits normal requests. */
internal object PlayZRootRestrictionFingerprint : Fingerprint(
    definingClass = "Lhd/b;",
    name = "c",
    returnType = "Z",
    parameters = emptyList(),
)

/** The non-TV companion-app block; its true result aborts ordinary request/player paths. */
internal object PlayZCompanionRestrictionFingerprint : Fingerprint(
    definingClass = "Ll5/a;",
    name = "P",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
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
 * Matches `PushService.d()V`, the `onNewToken` override whose body starts Firebase token work.
 * It is made a no-op along with the notification callback; Firebase initialization and shared
 * Remote Config components remain in the manifest.
 */
internal object PlayZPushTokenFingerprint : Fingerprint(
    definingClass = "Lcom/playz/tv/firebase/PushService;",
    name = "d",
    returnType = "V",
    parameters = emptyList(),
)
