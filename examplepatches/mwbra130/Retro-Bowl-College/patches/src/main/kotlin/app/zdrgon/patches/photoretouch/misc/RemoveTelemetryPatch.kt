package app.zdrgon.patches.photoretouch.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.photoretouch.shared.Constants.COMPATIBILITY_PHOTO_RETOUCH
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val removeTelemetryPatch = resourcePatch(
    name = "Remove telemetry",
    description = "Stops the app sending usage reports: the Firebase and Google background upload services are turned off in the app's settings file. Editing, exporting and all other features still work.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PHOTO_RETOUCH)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val targets = setOf(
            "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
            "com.google.android.gms.measurement.AppMeasurementService",
            "com.google.android.gms.measurement.AppMeasurementJobService",
            "com.google.android.gms.measurement.AppMeasurementReceiver"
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
                    "Photo Retouch telemetry: disabled $disabled of ${targets.size} upload " +
                        "components in the manifest; refusing to ship with the upload " +
                        "plumbing partly enabled."
                )
            }
            logger.info("Photo Retouch telemetry: all ${targets.size} upload components disabled in the manifest.")
        }
    }
}
