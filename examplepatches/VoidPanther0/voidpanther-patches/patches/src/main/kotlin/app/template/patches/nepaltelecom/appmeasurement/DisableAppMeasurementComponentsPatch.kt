package app.template.patches.nepaltelecom.appmeasurement

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NEPAL_TELECOM

@Suppress("unused")
val disableAppMeasurementComponentsPatch = patch(
    name = "Disable Nepal Telecom AppMeasurement components",
    description = "Disables the Google Analytics AppMeasurement receiver and services, " +
        "so queued events are not uploaded.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NEPAL_TELECOM)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()

            listOf(
                "com.google.android.gms.measurement.AppMeasurementReceiver",
                "com.google.android.gms.measurement.AppMeasurementService",
                "com.google.android.gms.measurement.AppMeasurementJobService",
            ).forEach { component ->
                application.elementByAttribute("android:name", component)
                    .setAttribute("android:enabled", "false")
            }
        }
    }
}