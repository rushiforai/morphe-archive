package app.template.patches.kimi

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.KIMI_COMPATIBILITY
import app.template.patches.shared.conditionalReturnVoid
import org.w3c.dom.Document
import org.w3c.dom.Element
import app.template.patches.shared.enablePhaseAiStatus

/** Prepends the runtime telemetry gate; the original body runs when telemetry is kept. */
internal fun MutableMethod.guardWithTelemetry() {
    conditionalReturnVoid(
        "Lapp/template/extension/phaseai/kimi/KimiHooks;",
        "telemetryDisabled",
    )
}

internal val KIMI_TRACKER_COMPONENTS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.bytedance.frameworks.core.apm.contentprovider.MonitorContentProvider",
    "com.bytedance.apm6.traffic.TrafficTransportService",
    "com.bytedance.applog.collector.Collector",
    "com.bytedance.applog.migrate.MigrateDetectorActivity",
)

internal val KIMI_AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

/** Disables first-party analytics and third-party telemetry without disabling chat or login. */

@Suppress("unused")
val kimiDisableTrackersPatch = patch(
    name = "Disable trackers",
    description = "Stops Kimi's event sink and AppLog forwarder (the shared msh_/android_tech_ " +
        "path plus ByteDance AppLog events and ALink attribution), MonitorCrash, ByteDance APM, " +
        "AppsFlyer and Firebase Analytics; switchable from Morphe settings at runtime. Disables " +
        "measurement, referrer, AppLog and APM components and removes advertising-ID " +
        "permissions. Chat, account requests, notifications, widgets and ML Kit are preserved.",
    default = true,
) {
    compatibleWith(KIMI_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("Lapp/template/extension/phaseai/kimi/KimiSettingsStatus;", "trackers")
        kimiEventSink.method.guardWithTelemetry()
        kimiAppLogEventForwarder.method.guardWithTelemetry()
        byteDanceAppLogEvent.method.guardWithTelemetry()
        byteDanceActivateALink.method.guardWithTelemetry()
        monitorCrashStart.method.guardWithTelemetry()
        monitorCrashAppLog.method.guardWithTelemetry()
        monitorCrashAppLogAsync.method.guardWithTelemetry()
        apmInsightInitialization.method.guardWithTelemetry()
        apmInsightStart.method.guardWithTelemetry()
        appsFlyerStart.method.guardWithTelemetry()
        appsFlyerStartWithListener.method.guardWithTelemetry()
        appsFlyerLogEvent.method.guardWithTelemetry()
        appsFlyerLogEventWithListener.method.guardWithTelemetry()
        appsFlyerLogSession.method.guardWithTelemetry()
        firebaseLogEvent.method.guardWithTelemetry()
        firebaseCollectionEnabled.method.guardWithTelemetry()

        document("AndroidManifest.xml").use(::applyKimiTelemetry)
    }
}

internal fun applyKimiTelemetry(document: Document) {
    val elements = document.getElementsByTagName("*")
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        if (element.tagName in setOf("activity", "activity-alias", "receiver", "service", "provider") &&
            element.getAttribute("android:name") in KIMI_TRACKER_COMPONENTS
        ) {
            element.setAttribute("android:enabled", "false")
            if (element.tagName == "provider") element.setAttribute("android:exported", "false")
        }
    }
    val permissions = document.getElementsByTagName("uses-permission")
    for (i in permissions.length - 1 downTo 0) {
        val element = permissions.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in KIMI_AD_PERMISSIONS) {
            element.parentNode.removeChild(element)
        }
    }
}
