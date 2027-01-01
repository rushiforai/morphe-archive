package app.win.patches.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.win.patches.shared.Constants.COMPATIBILITY_WIN
import app.win.patches.shared.resource.androidManifest
import app.win.patches.shared.resource.metaData

// ── Third-party trackers in WIN 3.2.1 (Google/Firebase are in DisableGoogleTelemetryPatch) ──
//
//   - Smartlook: full session *screen recording*. AndroidApplication.initSmartLook stops it,
//     then a Remote Config flag + hour window calls `Smartlook.start()`. Stubbing start() is the
//     one switch; the SmartlookInstaller provider only wires the SDK, it records nothing.
//   - Adjust: attribution + login/registration events. Without `Adjust.initSdk` every later
//     trackEvent / onResume / processDeeplink just logs "not initialized".
//   - Facebook: only Login is used by the app. App events are the SDK's own auto-logging, gated
//     by its manifest flags; Login keeps working.
//   - Salesforce Marketing Cloud: delivers the push notifications, so it stays. Its analytics,
//     Predictive Intelligence, geofencing and beacon (proximity) modules are switched off where
//     the app builds the config.

private object SmartlookStartFingerprint : Fingerprint(
    definingClass = "Lcom/smartlook/android/core/api/Smartlook;",
    name = "start",
    returnType = "V",
    parameters = listOf(),
)

private object AdjustInitSdkFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "initSdk",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustConfig;"),
)

private const val SFMC_BUILDER = "Lcom/salesforce/marketingcloud/MarketingCloudConfig\$Builder;"

/** `MarketingCloudConfig.Builder.set<X>Enabled(Z)` for the modules that only collect data. */
private class SfmcSetterFingerprint(setter: String) : Fingerprint(
    definingClass = SFMC_BUILDER,
    name = setter,
    returnType = SFMC_BUILDER,
    parameters = listOf("Z"),
)

private val SFMC_TRACKING_SETTERS = listOf(
    "setAnalyticsEnabled",
    "setPiAnalyticsEnabled",
    "setGeofencingEnabled",
    "setProximityEnabled",
)

private val disableTelemetryManifestPatch = resourcePatch {
    execute {
        androidManifest {
            metaData(
                "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
                "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
                "com.facebook.sdk.MonitorEnabled" to "false",
            )
        }
    }
}

@Suppress("unused")
val disableAllTelemetryPatch = bytecodePatch(
    name = "Disable All Telemetry",
    description = "Stops Smartlook session recording, Adjust attribution, Facebook app events and " +
        "Salesforce Marketing Cloud analytics, location and beacon tracking. Facebook login and " +
        "push notifications keep working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WIN)

    dependsOn(disableTelemetryManifestPatch)

    execute {
        SmartlookStartFingerprint.method.addInstruction(0, "return-void")
        AdjustInitSdkFingerprint.method.addInstruction(0, "return-void")
        SFMC_TRACKING_SETTERS.forEach { SfmcSetterFingerprint(it).method.addInstruction(0, "const/4 p1, 0x0") }
    }
}
