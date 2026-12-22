package app.template.patches.liner

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.LINER_COMPATIBILITY
import app.template.patches.shared.conditionalReturnVoid
import app.template.patches.shared.getFreeRegisterProvider
import org.w3c.dom.Document
import org.w3c.dom.Element
import app.template.patches.shared.enablePhaseAiStatus

/** Prepends the runtime telemetry gate; the original body runs when telemetry is kept. */
internal fun MutableMethod.guardWithTelemetry() {
    conditionalReturnVoid(
        "Lapp/template/extension/phaseai/liner/LinerHooks;",
        "telemetryDisabled",
    )
}

/**
 * Prepends the runtime telemetry gate for a RN bridge method whose promise must be
 * resolved before returning: when suppressed, resolve(null) then return; otherwise
 * fall through to the original body. The gate result register is proven free by
 * liveness analysis and is reused for the null argument after the branch.
 */
internal fun MutableMethod.guardWithTelemetryAndResolve(promiseParameter: Int) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrElse {
        // No provable free register: keep the original body rather than risk a
        // verifier failure (fail-open policy, rule #318).
        return
    }
    addInstructions(
        0,
        """
        invoke-static {}, Lapp/template/extension/phaseai/liner/LinerHooks;->telemetryDisabled()Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_telemetry
        const/4 v$resultRegister, 0x0
        invoke-interface {p$promiseParameter, v$resultRegister}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
        return-void
        :morphe_original_telemetry
        """.trimIndent(),
    )
}

internal val LINER_TRACKER_COMPONENTS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
)

/** Firebase Analytics collection/ad-id/screen flags present in Liner's manifest. */
internal val LINER_FIREBASE_ANALYTICS_METADATA = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
)

/**
 * Disables Liner's telemetry without touching chat, login or notifications:
 * Sentry auto-init, Airbridge attribution init and Firebase Analytics event
 * logging, switchable from Morphe settings at runtime. Measurement upload
 * components are disabled in the manifest.
 */

@Suppress("unused")
val linerDisableTrackersPatch = patch(
    name = "Disable trackers",
    description = "Stops Liner's Sentry crash/event reporting, Airbridge attribution and " +
        "Firebase Analytics event logging, native Analytics collection metadata and " +
        "measurement upload components; switchable from Morphe settings at runtime. " +
        "Chat, sign-in, notifications and widgets are preserved.",
    default = true,
) {
    compatibleWith(LINER_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("Lapp/template/extension/phaseai/liner/LinerSettingsStatus;", "telemetry")
        linerSentryInit.method.guardWithTelemetry()
        linerAirbridgeInit.method.guardWithTelemetry()
        linerFirebaseLogEvent.method.guardWithTelemetryAndResolve(promiseParameter = 3)

        document("AndroidManifest.xml").use(::applyLinerTelemetry)
    }
}

internal fun applyLinerTelemetry(document: Document) {
    val elements = document.getElementsByTagName("*")
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in LINER_TRACKER_COMPONENTS &&
            element.tagName in setOf("receiver", "service")
        ) {
            element.setAttribute("android:enabled", "false")
        }
        if (element.tagName == "meta-data") {
            val override = LINER_FIREBASE_ANALYTICS_METADATA[
                element.getAttribute("android:name")
            ]
            if (override != null) element.setAttribute("android:value", override)
        }
    }
}
