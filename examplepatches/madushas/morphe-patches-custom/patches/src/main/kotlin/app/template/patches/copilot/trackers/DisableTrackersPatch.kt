package app.template.patches.copilot.trackers

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.document
import app.template.patches.shared.Constants.COPILOT_COMPATIBILITY
import app.template.patches.shared.conditionalReturnFalse
import app.template.patches.shared.conditionalReturnVoid
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.patchLog
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val COPILOT_HOOKS = "Lapp/template/extension/phaseai/copilot/CopilotHooks;"
private const val COPILOT_STATUS = "Lapp/template/extension/phaseai/copilot/CopilotSettingsStatus;"

private val OPT_OUTS = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "com.microsoft.applications.telemetry.enableAutoUserSession" to "false",
)

private val TELEMETRY_COMPONENTS = setOf(
    "com.microsoft.office.officemobile.LensSDK.startercards.ContextualNotificationTelemetryReceiver",
    "com.microsoft.designer.core.editor.publish.PublishTelemetryBroadcastReceiver",
    "com.microsoft.office.appwarmup.service.TelemetryWorker",
)

/**
 * Stops Microsoft's non-functional telemetry SDKs: Aria/ACT, UCS, AppCenter/MERP, Sentry and
 * the Singular attribution SDK, plus the native Office Diagnostics structured trace bridge
 * (which also crashes in libmso20android.so on login-cancel diagnostic reports). Native
 * TelemetryManager entry points and the shared Aria ILogger implementation are neutralised,
 * plus the manifest opt-out meta-data and telemetry-only receivers. Firebase messaging/account
 * features stay intact.
 */
@Suppress("unused")
val copilotDisableTrackersPatch = patch(
    name = "Disable trackers",
    description = "Stops Microsoft Aria/ACT, UCS, AppCenter/MERP, Sentry, Singular and native " +
        "Office Diagnostics trace telemetry initialization and events, removes telemetry-only " +
        "manifest components, strips Microsoft/Firebase auto-session and analytics opt-ins, and " +
        "keeps Firebase messaging, account sign-in and Copilot features intact.",
    default = true,
) {
    category("Privacy")
    compatibleWith(COPILOT_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus(COPILOT_STATUS, "telemetry")

        gateVoidClass(
            "Lcom/microsoft/office/officemobile/unifiedtelemetry/ucs/UcsLoggerInstaller;",
            "UcsLoggerInstaller",
            "telemetryUcsDisabled",
        ) { !it.name.startsWith("<") && AccessFlags.PUBLIC.isSet(it.accessFlags) }
        // Native Office structured diagnostic traces (Diagnostics.b/c/d -> Diagnostics.a ->
        // Diagnostics_SendDiagnosticTraceNative). Besides being telemetry, this JNI path null-
        // dereferences in libmso20android.so when the app reports "Account not found for Activity
        // Center" after the credential picker is cancelled, killing the process with SIGSEGV.
        gateVoidClass(
            "Lcom/microsoft/office/diagnosticsapi/Diagnostics;",
            "Office native Diagnostics traces",
            "telemetryDiagnosticsDisabled",
        ) { !it.name.startsWith("<") && AccessFlags.PUBLIC.isSet(it.accessFlags) }
        gateVoidClass(
            "Lcom/microsoft/office/androidtelemetrymanager/TelemetryManager;",
            "TelemetryManager",
            "telemetryAppCenterDisabled",
        ) { !it.name.startsWith("<") && AccessFlags.PUBLIC.isSet(it.accessFlags) }
        gateVoidClass(
            "Lcom/microsoft/office/plat/telemetry/TelemetryHelper;",
            "TelemetryHelper",
            "telemetryAppCenterDisabled",
        ) { !it.name.startsWith("<") && it.name.startsWith("log") }
        gateVoidClass("Lcom/microsoft/applications/telemetry/core/v;", "Aria ILogger",
            "telemetryAriaDisabled") {
            !it.name.startsWith("<") && it.name.startsWith("log")
        }
        gateVoidClass("Lcom/microsoft/applications/telemetry/LogManager;", "Aria LogManager",
            "telemetryAriaDisabled") {
            !it.name.startsWith("<") && AccessFlags.STATIC.isSet(it.accessFlags) &&
                AccessFlags.PUBLIC.isSet(it.accessFlags)
        }
        gateSingular()
        gateOptional("Lcom/microsoft/office/officemobile/telemetry/sentry/b;", "Sentry",
            "telemetrySentryDisabled") { clazz ->
            clazz.methods.filter {
                it.name == "a" && it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;")
            }
        }
        document("AndroidManifest.xml").use(::applyCopilotTelemetryManifest)
        patchLog("Copilot telemetry disabled by default; toggle in Morphe settings")
    }
}

private fun gateVoidClass(
    descriptor: String,
    label: String,
    hook: String,
    predicate: (com.android.tools.smali.dexlib2.iface.Method) -> Boolean,
) {
    val clazz = try {
        mutableClassDefBy(descriptor)
    } catch (throwable: Throwable) {
        throw PatchException("Missing Copilot telemetry class: $label ($descriptor)", throwable)
    }
    val methods = clazz.methods.filter {
        it.returnType == "V" && it.implementation != null && predicate(it)
    }
    if (methods.isEmpty()) throw PatchException("No telemetry methods found in $label ($descriptor)")
    methods.forEach { method ->
        method.conditionalReturnVoid(COPILOT_HOOKS, hook)
    }
}

private fun gateSingular() {
    val clazz = try {
        mutableClassDefBy("Lcom/singular/sdk/Singular;")
    } catch (throwable: Throwable) {
        throw PatchException("Missing Copilot Singular SDK", throwable)
    }
    val names = setOf(
        "init", "event", "eventJSON", "revenue", "customRevenue", "adRevenue",
        "trackingOptIn", "trackingUnder13", "stopAllTracking", "limitDataSharing",
        "resumeAllTracking", "setCustomUserId", "setDeviceCustomUserId",
        "setFCMDeviceToken", "setGCMDeviceToken", "setIMEI",
        "setLimitAdvertisingIdentifiers", "setWrapperNameAndVersion",
        "setGlobalProperty", "unsetGlobalProperty", "clearGlobalProperties",
        "createReferrerShortLink", "onActivityPaused", "onActivityResumed",
    )
    val methods = clazz.methods.filter {
        it.name in names && AccessFlags.STATIC.isSet(it.accessFlags) &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && it.implementation != null
    }
    if (methods.none { it.name == "init" } || methods.none { it.name == "event" }) {
        throw PatchException("Missing Copilot Singular init/event anchors")
    }
    methods.forEach { method ->
        when (method.returnType) {
            "Z" -> method.conditionalReturnFalse(COPILOT_HOOKS, "telemetrySingularDisabled")
            "V" -> method.conditionalReturnVoid(COPILOT_HOOKS, "telemetrySingularDisabled")
        }
    }
}

private fun gateOptional(
    descriptor: String,
    label: String,
    hook: String,
    selector: (com.android.tools.smali.dexlib2.iface.ClassDef) -> List<com.android.tools.smali.dexlib2.iface.Method>,
) {
    val clazz = runCatching { mutableClassDefBy(descriptor) }.getOrNull() ?: return
    val methods = selector(clazz)
    if (methods.isEmpty()) {
        patchLog("Copilot $label telemetry anchor not present; skipping optional gate")
        return
    }
    methods.forEach { method ->
        if (method is app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
            method.conditionalReturnVoid(COPILOT_HOOKS, hook)
        }
    }
}

/** Idempotent manifest cleanup for telemetry opt-outs and telemetry-only components. */
internal fun applyCopilotTelemetryManifest(document: Document) {
    val elements = document.getElementsByTagName("*")
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in TELEMETRY_COMPONENTS) {
            element.setAttribute("android:enabled", "false")
            if (element.tagName == "provider") element.setAttribute("android:exported", "false")
        }
    }
    val metadata = document.getElementsByTagName("meta-data")
    val existing = (0 until metadata.length)
        .map { metadata.item(it) as? Element }
        .filterNotNull()
        .filter { it.getAttribute("android:name") in OPT_OUTS }
    existing.forEach { it.parentNode.removeChild(it) }
    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Copilot manifest has no <application> element")
    for ((name, value) in OPT_OUTS) {
        val element = document.createElement("meta-data")
        element.setAttribute("android:name", name)
        element.setAttribute("android:value", value)
        application.appendChild(element)
    }
}
