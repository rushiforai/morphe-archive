package app.zdrgon.patches.vidtv.misc

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object LicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

object InitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object PerformLocalInstallerCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "performLocalInstallerCheck",
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE),
)

object IsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
)

object ProcessResponseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "processResponse",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PRIVATE),
)

object StartPaywallActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
    accessFlags = listOf(AccessFlags.PRIVATE),
)

object StartErrorDialogActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startErrorDialogActivity",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE),
)

object ScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE),
)

object ExitActionRunFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient\$1;",
    name = "run",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object StopTrialFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "stopTrial",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.STATIC),
)

object TrialClientStopTrialFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/TrialClient;",
    name = "stopTrial",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

object HandleTrialEndFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "handleTrialEnd",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PROTECTED),
)

object LicenseActivityOnStartFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "onStart",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object AdManagerStartFingerprint : Fingerprint(
    definingClass = "Lcom/abdelmoataztrans/app/ads/AdManager;",
    name = "start",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object AdManagerPreloadAppOpenFingerprint : Fingerprint(
    definingClass = "Lcom/abdelmoataztrans/app/ads/AdManager;",
    name = "preloadAppOpen",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
)

object AdManagerPreloadInterstitialFingerprint : Fingerprint(
    definingClass = "Lcom/abdelmoataztrans/app/ads/AdManager;",
    name = "preloadInterstitial",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
)

object AdManagerPreloadRewardedFingerprint : Fingerprint(
    definingClass = "Lcom/abdelmoataztrans/app/ads/AdManager;",
    name = "preloadRewarded",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
)

object AdManagerShowAppOpenIfEligibleFingerprint : Fingerprint(
    definingClass = "Lcom/abdelmoataztrans/app/ads/AdManager;",
    name = "showAppOpenIfEligible",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
)

object AppTrackingRequestConsentThenStartFingerprint : Fingerprint(
    definingClass = "Lcom/abdelmoataztrans/app/ads/AppTracking;",
    name = "requestConsentThenStart",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lcom/abdelmoataztrans/app/ads/AdManager;",
        "Lkotlin/jvm/functions/Function0;",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object RemoteAdConfigInitFingerprint : Fingerprint(
    definingClass = "Lcom/abdelmoataztrans/app/ads/RemoteAdConfig;",
    name = "init",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(
        AccessFlags.PUBLIC,
        AccessFlags.FINAL,

        AccessFlags.DECLARED_SYNCHRONIZED,
    ),
)

object BannerAdBarFingerprint : Fingerprint(
    definingClass = "Lcom/abdelmoataztrans/app/ui/components/ComponentsKt;",
    name = "BannerAdBar",
    returnType = "V",
    parameters = listOf(
        "Landroidx/compose/ui/Modifier;",
        "Landroidx/compose/runtime/Composer;",
        "I",
        "I",
    ),
    accessFlags = listOf(
        AccessFlags.PUBLIC,
        AccessFlags.STATIC,
        AccessFlags.FINAL,
    ),
)

object NativeAdCardFingerprint : Fingerprint(
    definingClass = "Lcom/abdelmoataztrans/app/ui/screens/HomeScreenKt;",
    name = "NativeAdCard",
    returnType = "V",
    parameters = listOf(
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
    accessFlags = listOf(
        AccessFlags.PUBLIC,
        AccessFlags.STATIC,
        AccessFlags.FINAL,
    ),
)
