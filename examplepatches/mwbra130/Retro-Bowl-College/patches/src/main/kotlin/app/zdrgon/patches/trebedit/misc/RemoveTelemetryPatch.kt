package app.zdrgon.patches.trebedit.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.trebedit.shared.Constants.COMPATIBILITY_TREBEDIT
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val removeTelemetryPatch = bytecodePatch(
    name = "Remove telemetry",
    description = "Stops the app sending usage reports: Firebase analytics events are dropped and the background upload services are turned off. Editing, browsing and all other features still work.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TREBEDIT)

    dependsOn(
        resourcePatch(
            name = "Remove telemetry (manifest)",
            description = "Turns off Firebase's background upload services in the app's manifest. Part of Remove telemetry; the two are applied together.",
            default = true,
        ) {
            compatibleWith(COMPATIBILITY_TREBEDIT)

            execute {
                val logger = Logger.getLogger(this::class.java.name)

                val targets = setOf(
                    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
                    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
                    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
                    "com.google.firebase.sessions.SessionLifecycleService"
                )

                document("AndroidManifest.xml").use { doc ->
                    var disabled = 0
                    for (tag in listOf("service", "receiver", "activity", "provider")) {
                        val elements = doc.getElementsByTagName(tag)
                        for (i in 0 until elements.length) {
                            val element = elements.item(i) as Element
                            if (element.getAttribute("android:name") in targets) {
                                element.setAttribute("android:enabled", "false")
                                disabled++
                            }
                        }
                    }
                    if (disabled != targets.size) {
                        throw PatchException(
                            "TrebEdit telemetry: disabled $disabled of ${targets.size} upload " +
                                "components in the manifest; refusing to ship with the upload " +
                                "plumbing partly enabled."
                        )
                    }
                    logger.info("TrebEdit telemetry: all ${targets.size} upload components disabled in the manifest.")
                }
            }
        }
    )

    execute {

        AnalyticsLogEventFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent()
        )
    }
}
