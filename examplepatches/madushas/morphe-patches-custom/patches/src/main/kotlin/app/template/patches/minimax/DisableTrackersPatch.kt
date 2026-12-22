package app.template.patches.minimax

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.MINIMAX_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.conditionalReturnUnit
import app.template.patches.shared.kotlinUnitInstanceField
import app.template.patches.shared.conditionalReturnVoid
import app.template.patches.shared.returnVoid
import org.w3c.dom.Document
import org.w3c.dom.Element
import app.template.patches.shared.enablePhaseAiStatus

internal val MINIMAX_TRACKER_COMPONENTS = setOf(
    "com.sensorsdata.analytics.android.sdk.data.SensorsDataContentProvider",
    "com.sensorsdata.analytics.android.sdk.dialog.SchemeActivity",
    "com.appsflyer.referrer.INSTALL_PROVIDER",
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
)

private val MINIMAX_FIREBASE_TRACKING_REGISTRARS = setOf(
    "com.google.firebase.components:com.google.firebase.analytics.ktx.FirebaseAnalyticsLegacyRegistrar",
    "com.google.firebase.components:com.google.firebase.analytics.connector.internal.AnalyticsConnectorRegistrar",
    "com.google.firebase.components:com.google.firebase.crashlytics.ktx.FirebaseCrashlyticsKtxRegistrar",
    "com.google.firebase.components:com.google.firebase.crashlytics.FirebaseCrashlyticsKtxRegistrar",
    "com.google.firebase.components:com.google.firebase.crashlytics.CrashlyticsRegistrar",
)

private val MINIMAX_AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

internal const val MINIMAX_FACEBOOK_AUTO_LOG_EVENTS =
    "com.facebook.sdk.AutoLogAppEventsEnabled"
internal const val MINIMAX_FACEBOOK_ADVERTISER_ID_COLLECTION =
    "com.facebook.sdk.AdvertiserIDCollectionEnabled"

/** Disables Sensors/Meerkat and request logging while preserving chat, auth and model APIs. */

@Suppress("unused")
val miniMaxDisableTrackersPatch = patch(
    name = "Disable trackers",
    description = "Stops Sensors initialization/events, Meerkat reporting, Web telemetry and " +
        "OkHttp request/response logging; switchable from Morphe settings at runtime. Disables " +
        "Sensors, AppsFlyer referrer and measurement components, removes advertising-ID " +
        "permissions and Firebase Analytics/Crashlytics registrars. Chat, Firebase Auth, " +
        "Facebook login and model traffic are preserved.",
    default = true,
) {
    compatibleWith(MINIMAX_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val unitField = kotlinUnitInstanceField()
        enablePhaseAiStatus("Lapp/template/extension/phaseai/minimax/MiniMaxSettingsStatus;", "telemetry")
        sensorsInitialization.method.guardWithTelemetry(unitField, hook = "sensorsDisabled")
        sensorsLoginStatus.method.guardWithTelemetry(unitField, hook = "sensorsDisabled")
        sensorsOaid.method.guardWithTelemetry(unitField, returnUnit = true, hook = "sensorsDisabled")
        sensorsNewDevice.method.guardWithTelemetry(unitField, hook = "sensorsDisabled")
        sensorsEvent.method.guardWithTelemetry(unitField, hook = "sensorsDisabled")
        webEventLog.method.guardWithTelemetry(unitField, hook = "webTelemetryDisabled")
        requestFailureLog.method.guardWithTelemetry(unitField, hook = "networkLoggingDisabled")
        responseLog.method.guardWithTelemetry(unitField, hook = "networkLoggingDisabled")
        meerkatEvent.method.guardWithTelemetry(unitField, returnUnit = true, hook = "sensorsDisabled")

        document("AndroidManifest.xml").use(::applyMiniMaxTelemetry)
    }
}

/**
 * Prepends the runtime telemetry gate: off (the saved default), the original body runs and
 * nothing changes; on, the tracker call returns immediately. Register-safe: falls back to a
 * plain no-op guard when the first instruction's registers cannot be analysed.
 */
private fun MutableMethod.guardWithTelemetry(
    unitField: String,
    returnUnit: Boolean = false,
    hook: String = "telemetryDisabled",
) {
    val hooks = "Lapp/template/extension/phaseai/minimax/MiniMaxHooks;"
    if (returnUnit) conditionalReturnUnit(hooks, hook, unitField)
    else conditionalReturnVoid(hooks, hook)
}

internal fun applyMiniMaxTelemetry(document: Document) {
    val elements = document.getElementsByTagName("*")
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in MINIMAX_TRACKER_COMPONENTS) {
            element.setAttribute("android:enabled", "false")
            if (element.tagName == "provider") element.setAttribute("android:exported", "false")
        }
        if (element.tagName == "meta-data" &&
            element.getAttribute("android:name") == "firebase_analytics_collection_enabled"
        ) {
            element.setAttribute("android:value", "false")
        }
    }
    val metadata = document.getElementsByTagName("meta-data")
    for (i in metadata.length - 1 downTo 0) {
        val element = metadata.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in MINIMAX_FIREBASE_TRACKING_REGISTRARS) {
            element.parentNode.removeChild(element)
        }
    }
    val permissions = document.getElementsByTagName("uses-permission")
    for (i in permissions.length - 1 downTo 0) {
        val element = permissions.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in MINIMAX_AD_PERMISSIONS) {
            element.parentNode.removeChild(element)
        }
    }
    // FacebookInitProvider still initializes the SDK for Facebook login; only
    // turn off automatic app-event logging and advertiser-ID collection. Leave
    // AutoInitEnabled untouched so the login flow keeps its initializer.
    setApplicationMetadata(document, MINIMAX_FACEBOOK_AUTO_LOG_EVENTS, "false")
    setApplicationMetadata(document, MINIMAX_FACEBOOK_ADVERTISER_ID_COLLECTION, "false")
}

private fun setApplicationMetadata(document: Document, name: String, value: String) {
    val metadata = document.getElementsByTagName("meta-data")
    for (i in 0 until metadata.length) {
        val element = metadata.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") == name) {
            element.setAttribute("android:value", value)
            return
        }
    }
    val application = document.getElementsByTagName("application").item(0) as? Element ?: return
    val element = document.createElement("meta-data")
    element.setAttribute("android:name", name)
    element.setAttribute("android:value", value)
    application.appendChild(element)
}
