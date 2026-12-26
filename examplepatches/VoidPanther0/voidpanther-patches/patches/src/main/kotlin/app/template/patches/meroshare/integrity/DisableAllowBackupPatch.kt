package app.template.patches.meroshare.integrity

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableAllowBackupPatch = patch(
    name = "Disable allow backup",
    description = "Disables Android app backup so app data is not included in device backups.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single()
                .setAttribute("android:allowBackup", "false")
        }
    }
}
