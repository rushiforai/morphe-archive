package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableringermodechangePatch = bytecodePatch(
    name = "Disable Ringer Mode Change",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/AudioManager;",
            setOf("setRingerMode"),
        )
        if (patched > 0) logger.info("Disable Ringer Mode Change: neutralized $patched call(s)")
        else logger.warning("Disable Ringer Mode Change: no matching calls found. No changes applied.")
    }
}
