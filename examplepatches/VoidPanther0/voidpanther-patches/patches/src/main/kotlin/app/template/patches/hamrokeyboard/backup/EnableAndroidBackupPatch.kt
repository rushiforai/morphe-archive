package app.template.patches.hamrokeyboard.backup

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_NEPALI_KEYBOARD

@Suppress("unused")
val enableAndroidBackupPatch = patch(
    name = "Enable Android backup",
    description = "Enables Android app backup by setting allowBackup to true in the manifest.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_NEPALI_KEYBOARD)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            application.setAttribute("android:allowBackup", "true")
        }
    }
}
