package app.template.patches.qfxcinemas.manifest

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_QFX_CINEMAS

@Suppress("unused")
val disableBackupPatch = patch(
    name = "Disable QFX app backup",
    description = "Disables Android app backup in the manifest to reduce local data extraction surface.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_QFX_CINEMAS)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            application.setAttribute("android:allowBackup", "false")
        }
    }
}
