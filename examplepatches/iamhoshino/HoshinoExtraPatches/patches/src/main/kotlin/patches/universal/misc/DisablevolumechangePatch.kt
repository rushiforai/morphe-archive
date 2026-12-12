package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablevolumechangePatch = bytecodePatch(
    name = "Disable Volume Change",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/AudioManager;",
            setOf("setStreamVolume", "adjustStreamVolume"),
        )
        if (patched > 0) logger.info("Disable Volume Change: neutralized $patched call(s)")
        else logger.warning("Disable Volume Change: no matching calls found. No changes applied.")
    }
}
