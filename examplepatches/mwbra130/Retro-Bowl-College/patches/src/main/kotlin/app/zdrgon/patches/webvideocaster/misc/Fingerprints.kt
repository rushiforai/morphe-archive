package app.zdrgon.patches.webvideocaster.misc

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object SetPremiumAccountFingerprint : Fingerprint(
    definingClass = "Lv36;",
    name = "v",
    returnType = "V",
    parameters = listOf("Lt79;", "Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
    strings = listOf("Setting Has Premium: "),
)

object PremiumManagerInitFingerprint : Fingerprint(
    definingClass = "Le89;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Lcom/instantbits/cast/webvideo/WebVideoCasterApplication;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

object SignatureCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("Apk signature is invalid.", "Signature check ok"),
)

object LicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("Cannot check license with null context.", "Skipping license check in isolated process."),
)

object InitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object HandleTrialEndFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "handleTrialEnd",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PROTECTED),
    strings = listOf("Trial end event triggered; initiating full license check."),
)

object ProcessResponseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "processResponse",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PRIVATE),
    strings = listOf("License check succeeded.", "PAYWALL_INTENT"),
)

object StartPaywallActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
    accessFlags = listOf(AccessFlags.PRIVATE),
    strings = listOf("paywallintent", "activitytype"),
)

object StartErrorDialogActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startErrorDialogActivity",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE),
    strings = listOf("activitytype"),
)

object ScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE),
)

object ExitActionFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient\$1;",
    name = "run",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object LicenseActivityOnStartFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "onStart",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
    strings = listOf("activitytype", "Couldn't process license activity correctly."),
)

object StartupLauncherFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.DECLARED_SYNCHRONIZED),
)

object InitContextInstrumentationFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/InitContextProvider;",
    name = "tryToInitializeBasicInstrumentationForStartActivity",
    returnType = "V",
    parameters = listOf("Ljava/lang/Class;", "Ljava/lang/Object;"),
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    strings = listOf("mInstrumentation", "android.app.Instrumentation"),
)

object PairipApplicationAttachFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PROTECTED),
)

object ShowPaywallAndCloseAppFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "showPaywallAndCloseApp",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE),
    strings = listOf("paywallintent", "Paywall intent is not provided."),
)

object PaywallSendFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "lambda\$showPaywallAndCloseApp\$0",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.SYNTHETIC),
    strings = listOf("Paywall intent unexpectedly cancelled."),
)

object ShowErrorDialogFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "showErrorDialog",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE),
)

object LicenseActivityExitAppFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "exitApp",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PROTECTED),
)

object AppOnCreateShellFingerprint : Fingerprint(
    definingClass = "Lcom/instantbits/cast/webvideo/WebVideoCasterApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object SplashOnCreateShellFingerprint : Fingerprint(
    definingClass = "Lcom/instantbits/cast/webvideo/SplashActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object WebBrowserOnCreateShellFingerprint : Fingerprint(
    definingClass = "Lcom/instantbits/cast/webvideo/WebBrowser;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object WebBrowserOnDestroyShellFingerprint : Fingerprint(
    definingClass = "Lcom/instantbits/cast/webvideo/WebBrowser;",
    name = "onDestroy",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object WebBrowserOnPauseShellFingerprint : Fingerprint(
    definingClass = "Lcom/instantbits/cast/webvideo/WebBrowser;",
    name = "onPause",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object WebBrowserOnResumeShellFingerprint : Fingerprint(
    definingClass = "Lcom/instantbits/cast/webvideo/WebBrowser;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object WebBrowserOnStopShellFingerprint : Fingerprint(
    definingClass = "Lcom/instantbits/cast/webvideo/WebBrowser;",
    name = "onStop",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object PremiumOAuthOnCreateShellFingerprint : Fingerprint(
    definingClass = "Lcom/instantbits/cast/webvideo/premium/PremiumOAuthActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object ComponentActivityOnCreateShellFingerprint : Fingerprint(
    definingClass = "Landroidx/activity/ComponentActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object BluetoothValidationOnCreateShellFingerprint : Fingerprint(
    definingClass = "Landroidx/media3/session/BluetoothValidationActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object RevocationBoundServiceOnBindShellFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/auth/api/signin/RevocationBoundService;",
    name = "onBind",
    returnType = "Landroid/os/IBinder;",
    parameters = listOf("Landroid/content/Intent;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object RedirectUriReceiverOnCreateShellFingerprint : Fingerprint(
    definingClass = "Lnet/openid/appauth/RedirectUriReceiverActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object DtbOnCreateShellFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/device/ads/DTBInterstitialActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object DtbOnDestroyShellFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/device/ads/DTBInterstitialActivity;",
    name = "onDestroy",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object ApsOnCreateShellFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object ApsOnDestroyShellFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;",
    name = "onDestroy",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object UnexpectedErrorDispatcherFingerprint : Fingerprint(
    definingClass = "Lri;",
    name = "run",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("UTHS001", "UTHS002", "UTHS003", "Showing unexpected error because IP is empty"),
)
