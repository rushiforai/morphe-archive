package app.adrianoowo.patches.creative.backup

import app.adrianoowo.patches.creative.shared.Constants.COMPATIBILITY_CREATIVE
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

@Suppress("unused")
val enableBackupPatch = patch(
    name = "Enable app data backup",
    description = "Enables Android app data backup in AndroidManifest.xml so custom EQ presets and settings can be backed up.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CREATIVE)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: error("Missing <application> element in AndroidManifest.xml")

            application.setAttribute("android:allowBackup", "true")
            application.removeAttribute("android:fullBackupContent")
        }
    }
}
