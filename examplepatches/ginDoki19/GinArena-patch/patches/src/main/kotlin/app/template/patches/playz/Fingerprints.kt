package app.template.patches.playz

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.opcode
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

/**
 * Matches `ed.f.v(Context, ProApplication, JSONObject)yc.a`, the central `app.txt` JSON parser
 * that populates the remote-config fields used for banner/start/support/external ads.
 */
internal object PlayZParseAppConfigFingerprint : Fingerprint(
    definingClass = PLAYZ_DATA_HELPER_CLASS,
    name = "v",
    returnType = PLAYZ_CONFIG_CLASS,
    parameters = listOf(
        "Landroid/content/Context;",
        PLAYZ_APPLICATION_CLASS,
        "Lorg/json/JSONObject;",
    ),
    filters = listOf(
        string("start_ad"),
        string("banner_ad"),
        string("supportAd"),
        string("external_ad_enbled"),
        string("external_ad_repeat_after"),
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
 * the library's `RemoteMessage` lives in an obfuscated package (`Lub/n;` in 2.5) that moves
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
 * Matches `SplashActivity.onCreate`, which carries the Android 13+ `POST_NOTIFICATIONS` request.
 * Used only to silence that prompt once push delivery is gone.
 */
internal object PlayZSplashOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/playz/tv/activities/SplashActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("player_called"),
        opcode(Opcode.IF_LT),
        string("android.permission.POST_NOTIFICATIONS", location = MatchAfterImmediately()),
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
