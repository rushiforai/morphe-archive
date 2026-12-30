package app.template.patches.widgetly

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch

/**
 * Widgetly — com.alexisraimbault.widgetly.app
 * versionName 2.1.0, versionCode 7, minSdk 32.
 *
 * Unlock Pro (Entitlement.isPro / AppState.proActive / Lci.f), bypass PairIP,
 * disable analytics trackers. No ad SDK in this build.
 *
 * Local Pro only. Server-only features that check the backend may stay limited.
 */

private val WIDGETLY = Compatibility(
    name = "Widgetly",
    packageName = "com.alexisraimbault.widgetly.app",
    apkFileType = ApkFileType.APKS_REQUIRED,
    appIconColor = 0x5C6BC0,
    targets = listOf(
        AppTarget(version = "2.1.0", versionCode = 7, minSdk = 32),
    ),
)

private const val LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

// --- PairIP ---

private object WidgetlyPairipCheckLicenseFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    isStatic = true,
)

private object WidgetlyPairipInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

private object WidgetlyPairipScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = emptyList(),
)

private object WidgetlyPairipScheduleRepeatedLicenseCheckFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "scheduleRepeatedLicenseCheck",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/RepeatedCheckMetadata;"),
)

private object WidgetlyPairipBindToLicensingServiceFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "bindToLicensingService",
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("Connecting to the main licensing service..."),
)

private object WidgetlyPairipHandleErrorFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "handleError",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/LicenseCheckException;"),
)

private object WidgetlyPairipProcessResponseFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "processResponse",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
)

private object WidgetlyPairipStartPaywallActivityFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
)

private object WidgetlyPairipStartErrorDialogActivityFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "startErrorDialogActivity",
    returnType = "V",
    parameters = emptyList(),
)

/** private static isLocalCheckPassed()Z */
private object WidgetlyPairipIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = emptyList(),
    isStatic = true,
)

private object WidgetlyPairipInitiateFreshConnectionFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "initiateFreshLicensingServiceConnection",
    returnType = "V",
    parameters = listOf("Z"),
)

// --- Pro entitlement ---

/** Entitlement.isPro() — main Pro flag used across the app. */
private object WidgetlyEntitlementIsProFingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/entitlement/Entitlement;",
    name = "isPro",
    returnType = "Z",
    parameters = emptyList(),
)

/** AppState.getProActive() — persisted pro flag. */
private object WidgetlyAppStateGetProActiveFingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/store/AppState;",
    name = "getProActive",
    returnType = "Z",
    parameters = emptyList(),
)

/** Lci.f() — container helper that reads current entitlement isPro. */
private object WidgetlyContainerIsProFingerprint : Fingerprint(
    definingClass = "Lci;",
    name = "f",
    returnType = "Z",
    parameters = emptyList(),
)

/** Entitlements.canAddSetup(I, Z)Z */
private object WidgetlyCanAddSetupFingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/entitlement/Entitlements;",
    name = "canAddSetup",
    returnType = "Z",
    parameters = listOf("I", "Z"),
)

/** Entitlements.canAddWidget(List, Z)Z */
private object WidgetlyCanAddWidgetFingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/entitlement/Entitlements;",
    name = "canAddWidget",
    returnType = "Z",
    parameters = listOf("Ljava/util/List;", "Z"),
)

/** Entitlements.canUse(Feature, Z)Z */
private object WidgetlyCanUseFeatureFingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/entitlement/Entitlements;",
    name = "canUse",
    returnType = "Z",
    parameters = listOf("Lcom/alexisraimbault/widgetly/core/entitlement/Feature;", "Z"),
)

/** Entitlements.canUse(String, Z)Z */
private object WidgetlyCanUseStringFingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/entitlement/Entitlements;",
    name = "canUse",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Z"),
)

/** Entitlements.canUse(Lpv0, Z)Z */
private object WidgetlyCanUseLpv0Fingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/entitlement/Entitlements;",
    name = "canUse",
    returnType = "Z",
    parameters = listOf("Lpv0;", "Z"),
)

/** Entitlements.canUseAesthetic(String, Z)Z */
private object WidgetlyCanUseAestheticFingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/entitlement/Entitlements;",
    name = "canUseAesthetic",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Z"),
)

/** Entitlements.canUseWallpaper(String, Lj15, Z)Z */
private object WidgetlyCanUseWallpaperFingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/entitlement/Entitlements;",
    name = "canUseWallpaper",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Lj15;", "Z"),
)

// --- Analytics ---

private object WidgetlyRecordingTrackFingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/analytics/RecordingAnalyticsClient;",
    name = "track",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
)

private object WidgetlyRecordingIdentifyFingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/analytics/RecordingAnalyticsClient;",
    name = "identify",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

private object WidgetlyRecordingFlushFingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/analytics/RecordingAnalyticsClient;",
    name = "flush",
    returnType = "V",
    parameters = emptyList(),
)

private object WidgetlyRecordingSetEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/alexisraimbault/widgetly/core/analytics/RecordingAnalyticsClient;",
    name = "setEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium and bypass PairIP",
    description = "Unlocks Pro entitlements, bypasses PairIP license checks, and disables analytics tracking. Local Pro only; server-gated features may stay limited.",
    default = true,
) {
    compatibleWith(WIDGETLY)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // PairIP — soft-fail each method
        runCatching { WidgetlyPairipCheckLicenseFingerprint.method.returnEarly() }
        runCatching { WidgetlyPairipInitializeLicenseCheckFingerprint.method.returnEarly() }
        runCatching { WidgetlyPairipScheduleAppShutdownFingerprint.method.returnEarly() }
        runCatching { WidgetlyPairipScheduleRepeatedLicenseCheckFingerprint.method.returnEarly() }
        runCatching { WidgetlyPairipBindToLicensingServiceFingerprint.method.returnEarly() }
        runCatching { WidgetlyPairipHandleErrorFingerprint.method.returnEarly() }
        runCatching { WidgetlyPairipProcessResponseFingerprint.method.returnEarly() }
        runCatching { WidgetlyPairipStartPaywallActivityFingerprint.method.returnEarly() }
        runCatching { WidgetlyPairipStartErrorDialogActivityFingerprint.method.returnEarly() }
        runCatching { WidgetlyPairipInitiateFreshConnectionFingerprint.method.returnEarly() }
        runCatching {
            WidgetlyPairipIsLocalCheckPassedFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }

        // Pro core flags
        WidgetlyEntitlementIsProFingerprint.method.returnEarly(true)
        WidgetlyAppStateGetProActiveFingerprint.method.returnEarly(true)
        WidgetlyContainerIsProFingerprint.method.returnEarly(true)

        // Feature gates
        runCatching { WidgetlyCanAddSetupFingerprint.method.returnEarly(true) }
        runCatching { WidgetlyCanAddWidgetFingerprint.method.returnEarly(true) }
        runCatching { WidgetlyCanUseFeatureFingerprint.method.returnEarly(true) }
        runCatching { WidgetlyCanUseStringFingerprint.method.returnEarly(true) }
        runCatching { WidgetlyCanUseLpv0Fingerprint.method.returnEarly(true) }
        runCatching { WidgetlyCanUseAestheticFingerprint.method.returnEarly(true) }
        runCatching { WidgetlyCanUseWallpaperFingerprint.method.returnEarly(true) }

        // Analytics / trackers off
        runCatching { WidgetlyRecordingTrackFingerprint.method.returnEarly() }
        runCatching { WidgetlyRecordingIdentifyFingerprint.method.returnEarly() }
        runCatching { WidgetlyRecordingFlushFingerprint.method.returnEarly() }
        runCatching {
            WidgetlyRecordingSetEnabledFingerprint.method.addInstructions(
                0,
                """
                    const/4 p1, 0x0
                """,
            )
        }
    }
}
