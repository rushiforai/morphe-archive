package app.bensonheimer.patches.threecx.firebase

import app.bensonheimer.patches.threecx.shared.Constants.COMPATIBILITY_3CX
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import java.io.File
import java.io.IOException

@Suppress("unused")
val customFirebaseConfigurationPatch = patch(
    name = "Custom Firebase configuration",
    description = "Replaces the Firebase project of the app, which 3CX uses for push notifications and crash " +
        "reports, with the one of a google-services.json. Push notifications from a 3CX phone system then no " +
        "longer arrive, unless something sends them with this Firebase project. Without push, turn on " +
        "\"Keep active\" in 3CX so it stays connected. Not tested on a device.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_3CX)

    val googleServicesJson by filePathOption(
        key = "googleServicesJson",
        title = "google-services.json",
        description = "The google-services.json of your Firebase project. It needs an Android app with the " +
            "package name of 3CX, com.tcx.sipphone14.",
        required = true,
        allowedExtensions = listOf("json"),
    )

    execute {
        val file = File(googleServicesJson.orEmpty().trim())
        val json = try {
            file.readText()
        } catch (e: IOException) {
            // Morphe Manager passes content:// URIs it cannot map to a path, and the patcher needs file access.
            throw PatchException(
                "Could not read the google-services.json (${e.message}). In Morphe Manager, turn on " +
                    "\"Custom file picker\" in the settings, allow access to all files and choose the file again.",
                e,
            )
        }
        val resources = googleServicesResources(json, packageMetadata.packageName)

        resourceXml("res/values/strings.xml").use { strings ->
            resources.forEach { (name, value) -> strings.resource(name).text = value }
        }
    }
}
