package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableaudiorecordreleasePatch = bytecodePatch(
    name = "Disable Audio Record Release",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/AudioRecord;",
            setOf("release", "stop"),
        )
        if (patched > 0) logger.info("Disable Audio Record Release: neutralized $patched call(s)")
        else logger.warning("Disable Audio Record Release: no matching calls found. No changes applied.")
    }
}
