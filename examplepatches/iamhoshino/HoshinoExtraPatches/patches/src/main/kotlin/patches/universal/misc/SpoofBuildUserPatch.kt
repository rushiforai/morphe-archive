package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

@Suppress("unused")
val spoofBuildUserPatch = bytecodePatch(
    name = "Spoof Build User",
    default = false,
) {
    category("Spoof")
    val spoofValue by stringOption(
        key = "spoofBuildUser",
        title = "User",
        default = "android-build",
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val value = (spoofValue ?: "android-build").trim().ifEmpty { "android-build" }
        val patched = foldStaticStringField(
            "Landroid/os/Build;",
            mapOf("USER" to value),
        )
        if (patched > 0) logger.info("Spoof Build User: replaced $patched field read(s)")
        else logger.warning("Spoof Build User: no Build.USER reads found. No changes applied.")
    }
}
