package app.zdrgon.patches.alwaysonedge.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.alwaysonedge.shared.Constants.COMPATIBILITY_ALWAYS_ON_EDGE
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val removeTelemetryPatch = resourcePatch(
    name = "Remove telemetry",
    description = "Turns off Google's background upload services. The app has no analytics or crash reporting of its own, so this removes the one upload service it carries. All features still work.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ALWAYS_ON_EDGE)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val targets = setOf(
            "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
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
                    "Always On Edge telemetry: disabled $disabled of ${targets.size} datatransport " +
                        "components in the manifest; refusing to ship with the upload plumbing " +
                        "partly enabled."
                )
            }
            logger.info("Always On Edge telemetry: all ${targets.size} datatransport components disabled in the manifest.")
        }
    }
}
