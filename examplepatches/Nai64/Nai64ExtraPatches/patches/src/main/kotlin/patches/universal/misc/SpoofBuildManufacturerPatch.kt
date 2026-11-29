package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

@Suppress("unused")
val spoofBuildManufacturerPatch = bytecodePatch(
    name = "Spoof Build Manufacturer",
    default = false,
) {
    category("Spoof")
    val spoofValue by stringOption(
        key = "spoofBuildManufacturer",
        title = "Manufacturer",
        default = "Generic",
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val value = (spoofValue ?: "Generic").trim().ifEmpty { "Generic" }
        val patched = foldStaticStringField(
            "Landroid/os/Build;",
            mapOf("MANUFACTURER" to value),
        )
        if (patched > 0) logger.info("Spoof Build Manufacturer: replaced $patched field read(s)")
        else logger.warning("Spoof Build Manufacturer: no Build.MANUFACTURER reads found. No changes applied.")
    }
}
