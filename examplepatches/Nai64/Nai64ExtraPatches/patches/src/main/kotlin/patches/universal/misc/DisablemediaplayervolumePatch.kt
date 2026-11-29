package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablemediaplayervolumePatch = bytecodePatch(
    name = "Disable Media Player Volume",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/MediaPlayer;",
            setOf("setVolume"),
        )
        if (patched > 0) logger.info("Disable Media Player Volume: neutralized $patched call(s)")
        else logger.warning("Disable Media Player Volume: no matching calls found. No changes applied.")
    }
}
