package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

@Suppress("unused")
val spoofBuildDevicePatch = bytecodePatch(
    name = "Spoof Build Device",
    default = false,
) {
    category("Spoof")
    val spoofValue by stringOption(
        key = "spoofBuildDevice",
        title = "Device",
        default = "generic",
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val value = (spoofValue ?: "generic").trim().ifEmpty { "generic" }
        val patched = foldStaticStringField(
            "Landroid/os/Build;",
            mapOf("DEVICE" to value),
        )
        if (patched > 0) logger.info("Spoof Build Device: replaced $patched field read(s)")
        else logger.warning("Spoof Build Device: no Build.DEVICE reads found. No changes applied.")
    }
}
