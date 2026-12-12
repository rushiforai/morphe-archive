package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

@Suppress("unused")
val spoofBuildIdPatch = bytecodePatch(
    name = "Spoof Build ID",
    default = false,
) {
    category("Spoof")
    val spoofValue by stringOption(
        key = "spoofBuildId",
        title = "Build ID",
        default = "REL",
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val value = (spoofValue ?: "REL").trim().ifEmpty { "REL" }
        val patched = foldStaticStringField(
            "Landroid/os/Build;",
            mapOf("ID" to value),
        )
        if (patched > 0) logger.info("Spoof Build ID: replaced $patched field read(s)")
        else logger.warning("Spoof Build ID: no Build.ID reads found. No changes applied.")
    }
}
