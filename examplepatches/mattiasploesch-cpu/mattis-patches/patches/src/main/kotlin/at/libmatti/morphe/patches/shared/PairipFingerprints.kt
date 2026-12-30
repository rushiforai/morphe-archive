/*
 * Universelle PairIP-Fingerprints für alle Apps.
 * App-Patches sollen diese nur noch anwenden und keine eigenen PairIP-
 * Fingerprints mehr definieren.
 */
package at.libmatti.morphe.patches.shared

import app.morphe.patcher.Fingerprint

object PerformLocalInstallerCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "performLocalInstallerCheck",
    returnType = "Z",
    parameters = listOf(),
)

object IsIsolatedProcessFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isIsolatedProcess",
    returnType = "Z",
    parameters = listOf(),
)

object IsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = listOf(),
)

object IsForegroundFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isForeground",
    returnType = "Z",
    parameters = listOf(),
)

object HandleTrialEndFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "handleTrialEnd",
    returnType = "V",
    parameters = listOf(),
)

object VerifySignatureMatchesFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifySignatureMatches",
    returnType = "Z",
    parameters = listOf(
        "Ljava/lang/String;",
    ),
)

object VerifyIntegrityFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
    ),
    strings = listOf(
        "SHA-256",
        "Apk signature is invalid.",
        "Signature check ok",
    ),
)

object CheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
    ),
    strings = listOf(
        "Cannot check license with null context.",
        "Skipping license check in isolated process.",
    ),
)

object ProcessResponseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "processResponse",
    returnType = "V",
    parameters = listOf(
        "I",
        "Landroid/os/Bundle;",
    ),
)

object StartPaywallActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/PendingIntent;",
    ),
)

object LambdaStartPaywallActivity0Fingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "lambda\$startPaywallActivity\$0",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/PendingIntent;",
    ),
)

object StartLicenseActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startLicenseActivity",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Intent;",
    ),
)

object CreateResultListenerFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "createResultListener",
    returnType = "Lcom/pairip/licensecheck/ILicenseV2ResultListener;",
    parameters = listOf(
        "Lcom/pairip/licensecheck/LicenseClient;",
    ),
)

object InitiateFreshLicensingServiceConnectionFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initiateFreshLicensingServiceConnection",
    returnType = "V",
    parameters = listOf(
        "Z",
    ),
)

object LambdaRetryOrThrow1Fingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "lambda\$retryOrThrow\$1",
    returnType = "V",
    parameters = listOf(
        "Z",
    ),
)

object CheckLicenseInternalFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicenseInternal",
    returnType = "V",
    parameters = listOf(
        "Landroid/os/IBinder;",
    ),
)

object OnServiceConnectedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "onServiceConnected",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/ComponentName;",
        "Landroid/os/IBinder;",
    ),
)

object OnServiceDisconnectedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "onServiceDisconnected",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/ComponentName;",
    ),
)

object StopTrialFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "stopTrial",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
    ),
)

object CheckTrialStatusFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkTrialStatus",
    returnType = "Lcom/pairip/licensecheck/TrialStatus;",
    parameters = listOf(),
)

object StartErrorDialogActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startErrorDialogActivity",
    returnType = "V",
    parameters = listOf(),
)

object LambdaHandleError0Fingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "lambda\$handleError\$0",
    returnType = "V",
    parameters = listOf(
        "Lcom/pairip/licensecheck/LicenseCheckException;",
    ),
)

object LicenseActivityOnStartFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "onStart",
    returnType = "V",
    parameters = listOf(),
)

object ShowPaywallAndCloseAppFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "showPaywallAndCloseApp",
    returnType = "V",
    parameters = listOf(),
)

object LambdaShowPaywallAndCloseApp0Fingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "lambda\$showPaywallAndCloseApp\$0",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/PendingIntent;",
    ),
)

object ShowErrorDialogFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "showErrorDialog",
    returnType = "V",
    parameters = listOf(),
)

object LambdaShowErrorDialog0Fingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "lambda\$showErrorDialog\$0",
    returnType = "V",
    parameters = listOf(),
)

object LambdaShowErrorDialog1Fingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "lambda\$showErrorDialog\$1",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/DialogInterface;",
        "I",
    ),
)

object LicenseContentProviderOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseContentProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

object TrialClientStopTrialFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/TrialClient;",
    name = "stopTrial",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
    ),
)

object TrialClientCheckTrialStatusFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/TrialClient;",
    name = "checkTrialStatus",
    returnType = "I",
    parameters = listOf(
        "Landroid/content/Context;",
    ),
)

object InitContextProviderInstrumentationFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/InitContextProvider;",
    name = "tryToInitializeBasicInstrumentationForStartActivity",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/Class;",
        "Ljava/lang/Object;",
    ),
)

object InitContextProviderCreateContextFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/InitContextProvider;",
    name = "tryToCreateContextForBindingApp",
    returnType = "Landroid/content/Context;",
    parameters = listOf(),
)
