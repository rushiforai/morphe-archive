package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

@Suppress("unused")
val spoofBuildHostPatch = bytecodePatch(
    name = "Spoof Build Host",
    default = false,
) {
    category("Spoof")
    val spoofValue by stringOption(
        key = "spoofBuildHost",
        title = "Host",
        default = "localhost",
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val value = (spoofValue ?: "localhost").trim().ifEmpty { "localhost" }
        val patched = foldStaticStringField(
            "Landroid/os/Build;",
            mapOf("HOST" to value),
        )
        if (patched > 0) logger.info("Spoof Build Host: replaced $patched field read(s)")
        else logger.warning("Spoof Build Host: no Build.HOST reads found. No changes applied.")
    }
}
