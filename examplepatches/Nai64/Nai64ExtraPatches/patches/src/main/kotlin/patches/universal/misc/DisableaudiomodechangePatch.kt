package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableaudiomodechangePatch = bytecodePatch(
    name = "Disable Audio Mode Change",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/AudioManager;",
            setOf("setMode"),
        )
        if (patched > 0) logger.info("Disable Audio Mode Change: neutralized $patched call(s)")
        else logger.warning("Disable Audio Mode Change: no matching calls found. No changes applied.")
    }
}
