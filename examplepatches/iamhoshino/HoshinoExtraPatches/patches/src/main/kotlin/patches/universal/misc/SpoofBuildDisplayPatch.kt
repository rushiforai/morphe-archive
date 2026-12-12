package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

@Suppress("unused")
val spoofBuildDisplayPatch = bytecodePatch(
    name = "Spoof Build Display",
    default = false,
) {
    category("Spoof")
    val spoofValue by stringOption(
        key = "spoofBuildDisplay",
        title = "Display ID",
        default = "generic",
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val value = (spoofValue ?: "generic").trim().ifEmpty { "generic" }
        val patched = foldStaticStringField(
            "Landroid/os/Build;",
            mapOf("DISPLAY" to value),
        )
        if (patched > 0) logger.info("Spoof Build Display: replaced $patched field read(s)")
        else logger.warning("Spoof Build Display: no Build.DISPLAY reads found. No changes applied.")
    }
}
