package app.zdrgon.patches.digitaltoprintable.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.digitaltoprintable.shared.Constants.COMPATIBILITY_DIGITAL_TO_PRINTABLE
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val removeTelemetryPatch = bytecodePatch(
    name = "Remove telemetry",
    description = "Stops the app sending usage reports and install tracking. Converting notes and all other features still work.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DIGITAL_TO_PRINTABLE)

    dependsOn(
        resourcePatch(
            name = "Remove telemetry (manifest)",
            description = "Turns off background upload services and removes the install tracking permission. Part of Remove telemetry; the two are applied together.",
            default = true,
        ) {
            compatibleWith(COMPATIBILITY_DIGITAL_TO_PRINTABLE)

            execute {
                val logger = Logger.getLogger(this::class.java.name)

                val transportTargets = setOf(
                    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
                    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
                    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
                )

                val trackingPermissions = setOf(
                    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
                )

                val collectionFlags = listOf(
                    "app_data_collection_default_enabled",
                    "firebase_analytics_collection_enabled",
                    "firebase_crashlytics_collection_enabled",
                )

                document("AndroidManifest.xml").use { doc ->
                    val application = doc.getElementsByTagName("application").item(0) as Element

                    for (flag in collectionFlags) {
                        var meta: Element? = null
                        val children = application.childNodes
                        for (i in 0 until children.length) {
                            val node = children.item(i)
                            if (node is Element && node.tagName == "meta-data" &&
                                node.getAttribute("android:name") == flag
                            ) {
                                meta = node
                                break
                            }
                        }
                        val element = meta ?: doc.createElement("meta-data").also {
                            it.setAttribute("android:name", flag)
                            application.appendChild(it)
                        }
                        element.removeAttribute("android:resource")
                        element.setAttribute("android:value", "false")
                    }
                    logger.info("Digital To Printable telemetry: Firebase data collection flags set to false.")

                    var disabled = 0
                    for (tag in listOf("service", "receiver", "activity", "provider")) {
                        val elements = doc.getElementsByTagName(tag)
                        for (i in 0 until elements.length) {
                            val element = elements.item(i) as Element
                            if (element.getAttribute("android:name") in transportTargets) {
                                element.setAttribute("android:enabled", "false")
                                disabled++
                            }
                        }
                    }
                    if (disabled != transportTargets.size) {
                        throw PatchException(
                            "Digital To Printable telemetry: disabled $disabled of ${transportTargets.size} " +
                                "datatransport components in the manifest; refusing to ship with the upload " +
                                "plumbing partly enabled."
                        )
                    }
                    logger.info("Digital To Printable telemetry: all ${transportTargets.size} datatransport components disabled in the manifest.")

                    val permissions = doc.getElementsByTagName("uses-permission")
                    val toRemove = mutableListOf<Element>()
                    for (i in 0 until permissions.length) {
                        val element = permissions.item(i) as Element
                        if (element.getAttribute("android:name") in trackingPermissions) {
                            toRemove.add(element)
                        }
                    }
                    if (toRemove.size != trackingPermissions.size) {
                        throw PatchException(
                            "Digital To Printable telemetry: found ${toRemove.size} of ${trackingPermissions.size} " +
                                "tracking permissions in the manifest; refusing to ship with them partly present."
                        )
                    }
                    for (element in toRemove) {
                        element.parentNode.removeChild(element)
                    }
                    logger.info("Digital To Printable telemetry: install-referrer permission removed from the manifest.")
                }
            }
        }
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        AnalyticsInitFingerprint.method.addInstructions(0, "return-void")
        AnalyticsInitNoArgFingerprint.method.addInstructions(0, "return-void")
        AnalyticsTrackFingerprint.method.addInstructions(0, "return-void")
        AnalyticsTrackParamFingerprint.method.addInstructions(0, "return-void")
        AnalyticsTrackMapFingerprint.method.addInstructions(0, "return-void")
        AnalyticsForceFlushFingerprint.method.addInstructions(0, "return-void")
        logger.info("Digital To Printable telemetry: AnalyticsTelemetry init/track/forceFlush disabled.")

        InstallAttributionCaptureFingerprint.method.addInstructions(0, "return-void")
        InstallAttributionSyncFingerprint.method.addInstructions(0, "return-void")
        logger.info("Digital To Printable telemetry: install attribution capture/sync disabled.")
    }
}
