package app.template.patches.hamropatro.manifest

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_PATRO

@Suppress("unused")
val disableAppDataBackupPatch = patch(
    name = "Disable app data backup",
    description = "Sets allowBackup to false, so app data is not included in Android backups.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_PATRO)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single().setAttribute("android:allowBackup", "false")
        }
    }
}
