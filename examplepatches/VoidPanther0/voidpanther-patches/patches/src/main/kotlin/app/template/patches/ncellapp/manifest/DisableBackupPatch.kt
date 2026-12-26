package app.template.patches.ncellapp.manifest

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NCELL_APP

@Suppress("unused")
val disableBackupPatch = patch(
    name = "Disable Ncell app backup",
    description = "Forces android:allowBackup to false on the application manifest.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NCELL_APP)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single()
                .setAttribute("android:allowBackup", "false")
        }
    }
}
