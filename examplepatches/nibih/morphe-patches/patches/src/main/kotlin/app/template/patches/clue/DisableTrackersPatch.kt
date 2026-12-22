package app.template.patches.clue

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.CLUE_COMPATIBILITY
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element
import org.w3c.dom.Node

private val AdjustInitSdkFingerprint = Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "initSdk",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustConfig;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

private val AdjustTrackEventFingerprint = Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "trackEvent",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustEvent;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

private val AdjustTrackAdRevenueFingerprint = Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "trackAdRevenue",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustAdRevenue;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

private val AdjustOnResumeFingerprint = Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

private val BrazeCompanionIsDisabledFingerprint = Fingerprint(
    definingClass = "Lcom/braze/Braze\$Companion;",
    name = "isDisabled",
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

private val BrazeCompanionOfflineFingerprint = Fingerprint(
    definingClass = "Lcom/braze/Braze\$Companion;",
    name = "getOutboundNetworkRequestsOffline",
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

private val BrazeFlushFingerprint = Fingerprint(
    definingClass = "Lcom/braze/Braze;",
    name = "requestImmediateDataFlush",
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private val DatadogRumProviderOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/datadog/android/rum/DdRumContentProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

private val FirebaseCurrentScreenFingerprint = Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setCurrentScreen",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;", "Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private val AppMeasurementLogEventFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/measurement/AppMeasurement;",
    name = "logEventInternal",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private val AppMeasurementUserPropertyFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/measurement/AppMeasurement;",
    name = "setConditionalUserProperty",
    returnType = "V",
    parameters = listOf("Lcom/google/android/gms/measurement/AppMeasurement\$ConditionalUserProperty;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

/**
 * Disables third-party ad attribution and telemetry SDKs bundled in Clue:
 * Adjust, Braze, Datadog RUM, Firebase Analytics/AppMeasurement event forwarding,
 * consent flags, and AD_ID permission.
 * Verified against Clue 275.0 (3195), 281.0 (3201), 282.0 (3202), and 283.0 (3203).
 */
@Suppress("unused")
val clueDisableTrackersPatch = bytecodePatch(
    name = "Disable trackers and analytics",
    description = "Disables Adjust, Braze telemetry, Datadog RUM, Firebase Analytics/AppMeasurement event forwarding, and strips the AD_ID permission.",
    default = false,
) {
    compatibleWith(CLUE_COMPATIBILITY)

    dependsOn(
        resourcePatch {
            execute {
                document("AndroidManifest.xml").use { doc ->
                    // Remove Advertising ID permission.
                    val perms = doc.getElementsByTagName("uses-permission")
                    val toRemove = (0 until perms.length)
                        .mapNotNull { perms.item(it) as? Element }
                        .filter { it.getAttribute("android:name") == "com.google.android.gms.permission.AD_ID" }
                    toRemove.forEach { it.parentNode?.removeChild(it) }

                    // Disable Firebase Analytics & Google ad/analytics storage flags.
                    val appNode = doc.getElementsByTagName("application").item(0) ?: return@use

                    fun Node.upsertMeta(name: String, value: String) {
                        val existing = (0 until childNodes.length)
                            .map { childNodes.item(it) }
                            .firstOrNull { node ->
                                node.nodeName == "meta-data" &&
                                    node.attributes?.getNamedItem("android:name")?.nodeValue == name
                            } as? Element
                        if (existing != null) {
                            existing.setAttribute("android:value", value)
                            return
                        }
                        val meta = (ownerDocument ?: doc).createElement("meta-data") as Element
                        meta.setAttribute("android:name", name)
                        meta.setAttribute("android:value", value)
                        appendChild(meta)
                    }

                    appNode.upsertMeta("firebase_analytics_collection_deactivated", "true")
                    appNode.upsertMeta("google_analytics_default_allow_analytics_storage", "false")
                    appNode.upsertMeta("google_analytics_default_allow_ad_storage", "false")
                    appNode.upsertMeta("google_analytics_default_allow_ad_user_data", "false")
                    appNode.upsertMeta("google_analytics_default_allow_ad_personalization_signals", "false")
                }
            }
        },
    )

    execute {
        listOf(
            AdjustInitSdkFingerprint,
            AdjustTrackEventFingerprint,
            AdjustTrackAdRevenueFingerprint,
            AdjustOnResumeFingerprint,
            BrazeFlushFingerprint,
            FirebaseCurrentScreenFingerprint,
            AppMeasurementLogEventFingerprint,
            AppMeasurementUserPropertyFingerprint,
        ).forEach { fp ->
            fp.methodOrNull?.addInstruction(0, "return-void")
        }

        // Prepend early return without removing instructions so try/catch blocks remain valid.
        listOf(
            BrazeCompanionIsDisabledFingerprint,
            BrazeCompanionOfflineFingerprint,
            DatadogRumProviderOnCreateFingerprint,
        ).forEach { fp ->
            fp.methodOrNull?.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        }
    }
}
