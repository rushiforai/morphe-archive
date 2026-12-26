package app.template.patches.nepaltelecom.manifest

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NEPAL_TELECOM

@Suppress("unused")
val disableAppBackupPatch = patch(
    name = "Disable app backup",
    description = "Disables Android app backup by setting allowBackup to false in the manifest.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NEPAL_TELECOM)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            application.setAttribute("android:allowBackup", "false")
        }
    }
}
