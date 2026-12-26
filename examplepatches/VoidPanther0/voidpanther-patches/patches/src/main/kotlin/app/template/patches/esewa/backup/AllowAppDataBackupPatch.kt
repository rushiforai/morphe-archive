package app.template.patches.esewa.backup

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val allowAppDataBackupPatch = patch(
    name = "Allow app data backup",
    description = "Sets android:allowBackup to true so the app's data can be backed up. " +
        "This lowers security, and modern Android ignores adb backup for most apps.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single()
                .setAttribute("android:allowBackup", "true")
        }
    }
}
