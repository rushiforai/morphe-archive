/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.goodreads

import app.fakh.patches.goodreads.shared.Constants.COMPATIBILITY_GOODREADS
import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

/** The app's one call that records an event with Amazon Minerva. */
private object MinervaRecordFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/amazon/minerva/client/thirdparty/api/AmazonMinervaV2;",
            parameters = listOf(
                "Lcom/amazon/minerva/client/thirdparty/api/MetricEvent;",
                "Lcom/amazon/minerva/client/thirdparty/api/callback/MetricRecordCallback;",
            ),
        ),
    ),
    custom = { _, classDef -> classDef.type.startsWith("Lcom/goodreads/") },
)

/** The app's one sender of Amazon Kindle FastMetrics records. */
private object FastMetricsEmitFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/amazon/kindle/fastmetrics/client/FastMetricsBatchingClient;",
            name = "emitRecord",
        ),
    ),
    custom = { _, classDef -> !classDef.type.startsWith("Lcom/amazon/") },
)

/** The Amazon Pinpoint upload of recorded events. Push registration uses the targeting client, which stays. */
private object PinpointSubmitFingerprint : Fingerprint(
    definingClass = "Lcom/amazonaws/mobileconnectors/pinpoint/analytics/AnalyticsClient;",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("Submitting events."),
)

/** Where Minerva stores every metric, including those of the Amazon sign-in and experiment SDKs. */
private object MinervaStoreFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/minerva/client/thirdparty/MinervaServiceManager;",
    returnType = "V",
    parameters = listOf("Lcom/amazon/minerva/client/thirdparty/metric/IonMetricEvent;"),
    strings = listOf("Can't record metric event. metricGroupId: %s, schemaId: %s"),
)

/** The loop that sends Minerva's stored batches. Every upload goes through it, Minerva's own health metrics included. */
private object MinervaUploadFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/minerva/client/thirdparty/transport/MetricsTransmissionManager;",
    returnType = "Z",
    parameters = listOf("Ljava/util/List;"),
    strings = listOf("Transmission succeeded."),
)

/** Turns off Bugsnag's own reporting and the advertising permissions. */
private val trackingManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val declared = document.getElementsByTagName("meta-data")
            // Bugsnag still starts, because the app calls it afterwards. Reports it is asked to send go nowhere.
            mapOf(
                "AUTO_DETECT_ERRORS" to "false",
                "AUTO_TRACK_SESSIONS" to "false",
                "ENDPOINT_NOTIFY" to "https://localhost",
                "ENDPOINT_SESSIONS" to "https://localhost",
            ).forEach { (key, value) ->
                val name = "com.bugsnag.android.$key"
                val entry = (0 until declared.length).map { declared.item(it) as Element }
                    .firstOrNull { it.getAttribute("android:name") == name }
                    ?: document.createElement("meta-data").also {
                        it.setAttribute("android:name", name)
                        application.appendChild(it)
                    }
                entry.setAttribute("android:value", value)
            }

            val permissions = document.getElementsByTagName("uses-permission")
            (0 until permissions.length).map { permissions.item(it) as Element }
                .filter {
                    val name = it.getAttribute("android:name")
                    name == "com.google.android.gms.permission.AD_ID" ||
                        name.startsWith("android.permission.ACCESS_ADSERVICES_")
                }
                .also { if (it.isEmpty()) throw PatchException("Goodreads: no advertising permission in the manifest.") }
                .forEach { it.parentNode.removeChild(it) }
        }
    }
}

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Turns off analytics and tracking.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOODREADS)
    category("Privacy")
    dependsOn(firebaseManifestPatch(), trackingManifestPatch)

    execute {
        listOf(
            MinervaRecordFingerprint,
            FastMetricsEmitFingerprint,
            PinpointSubmitFingerprint,
            MinervaStoreFingerprint,
        ).forEach { it.method.addInstruction(0, "return-void") }
        // Reports that nothing was sent.
        MinervaUploadFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
