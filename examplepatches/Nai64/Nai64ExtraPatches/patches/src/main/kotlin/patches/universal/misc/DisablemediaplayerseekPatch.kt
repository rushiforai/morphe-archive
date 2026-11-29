package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablemediaplayerseekPatch = bytecodePatch(
    name = "Disable Media Player Seek",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/MediaPlayer;",
            setOf("seekTo"),
        )
        if (patched > 0) logger.info("Disable Media Player Seek: neutralized $patched call(s)")
        else logger.warning("Disable Media Player Seek: no matching calls found. No changes applied.")
    }
}
