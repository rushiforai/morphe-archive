package patches.universal.manifest

import app.morphe.patcher.patch.resourcePatch
import java.util.logging.Logger

@Suppress("unused")
val allowBackupPatch = resourcePatch(
    name = "Allow Backup",
    default = false,
) {
    category("Manifest")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var applied = false
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.documentElement.applicationOrNull() ?: return@use
            app.setAttributeNS(NS_ANDROID, "android:allowBackup", "true")
            applied = true
        }
        if (applied) logger.info("Allow Backup: android:allowBackup set to true")
        else logger.warning("Allow Backup: no application element found")
    }
}
