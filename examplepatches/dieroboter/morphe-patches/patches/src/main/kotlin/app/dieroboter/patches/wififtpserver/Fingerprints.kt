package app.dieroboter.patches.wififtpserver

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val MAIN_ACTIVITY = "Lcom/medhaapps/wififtpserver/activity/MainActivity;"
private const val FTP_SERVICE = "Lcom/medhaapps/wififtpserver/service/FTPService;"

/**
 * MainActivity.r()V
 * One-shot, AtomicBoolean-guarded: MobileAds.initialize(context), then v() to build the banner.
 */
object AdsInitFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "r",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/MobileAds;",
            name = "initialize"
        )
    )
)

/**
 * MainActivity.u()V
 * Creates the AdView, sets a large anchored adaptive banner size (360dp),
 * sets the ad unit id below,
 * adds it to @id/adContainer and posts the delayed load runnable.
 */
object BannerBuildFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "u",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("ca-app-pub-5422934368992988/8908724157")
    )
)

/**
 * The GMS consent component's can-request-ads gate, a()Z in an R8-obfuscated class.
 * Identified only by its SharedPreferences keys: returns true when
 * "is_pub_misconfigured" is set or "consent_status" is NOT_REQUIRED (1) or OBTAINED (3).
 * No defining class / name is declared: both change between builds, the strings do not.
 */
object ConsentGateFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("is_pub_misconfigured"),
        string("consent_status")
    )
)

/**
 * The consent info update task, run()V in an R8-obfuscated class.
 * Matched by name + the two UMP preference keys it writes after a consent
 * update; either string alone could appear in another SDK's run()V.
 */
object ConsentUpdateTaskFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("consent_status"),
        string("privacy_options_requirement_status")
    )
)

/**
 * The app-wide Firebase Crashlytics wrapper (R8-obfuscated class, static a() accessor,
 * b(String) = log, c(Throwable) = recordException). Identified by the error string in a()
 * for when the Crashlytics component is missing.
 */
object CrashlyticsWrapperFingerprint : Fingerprint(
    filters = listOf(
        string("FirebaseCrashlytics component is not present.")
    )
)

/**
 * FTPService.e(I)V
 * Registers the mDNS/NSD service advertisement ("WiFiFTP", "_ftp._tcp") on the server port.
 */
object NsdRegisterFingerprint : Fingerprint(
    definingClass = FTP_SERVICE,
    name = "e",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        string("WiFiFTP"),
        string("_ftp._tcp")
    )
)
