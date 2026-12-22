package app.template.patches.deepseek

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.DEEPSEEK_COMPATIBILITY
import app.template.patches.shared.conditionalReturnVoid
import app.template.patches.shared.returnVoid
import org.w3c.dom.Document
import org.w3c.dom.Element
import app.template.patches.shared.enablePhaseAiStatus

/** Prepends the runtime telemetry gate; the original body runs when telemetry is kept. */
private fun MutableMethod.guardWithTelemetry() {
    conditionalReturnVoid(
        "Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;",
        "telemetryDisabled",
    )
}

internal val DEEPSEEK_TRACKER_COMPONENTS = setOf(
    "com.bytedance.applog.collector.Collector",
    "com.bytedance.applog.migrate.MigrateDetectorActivity",
    "com.bytedance.frameworks.core.apm.contentprovider.MonitorContentProvider",
    "com.bytedance.apm6.traffic.TrafficTransportService",
)

/** Disables ByteDance APM, AppLog and WebView upload paths, not app content or chat traffic. */

@Suppress("unused")
val deepSeekDisableTrackersPatch = patch(
    name = "Disable trackers",
    description = "Stops ByteDance ApmInsight initialization/start and WebView report/custom " +
        "uploads; switchable from Morphe settings at runtime. Disables AppLog collector/migration, " +
        "APM monitor provider and traffic transport components. DeepSeek chat, search, uploads " +
        "and WebView rendering are preserved.",
    default = true,
) {
    compatibleWith(DEEPSEEK_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("Lapp/template/extension/phaseai/deepseek/DeepSeekSettingsStatus;", "trackers")
        apmInitialization.method.guardWithTelemetry()
        apmStart.method.guardWithTelemetry()
        webViewReport.method.guardWithTelemetry()
        webViewReportTruly.method.guardWithTelemetry()
        webViewReportDirectly.method.guardWithTelemetry()
        webViewCustomReport.method.guardWithTelemetry()
        webViewCustomReportExtended.method.guardWithTelemetry()

        document("AndroidManifest.xml").use(::applyDeepSeekTelemetry)
    }
}

internal fun applyDeepSeekTelemetry(document: Document) {
    val elements = document.getElementsByTagName("*")
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in DEEPSEEK_TRACKER_COMPONENTS) {
            element.setAttribute("android:enabled", "false")
            if (element.tagName == "provider") element.setAttribute("android:exported", "false")
        }
    }
}
