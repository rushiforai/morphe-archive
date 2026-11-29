package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablemediaplayerreleasePatch = bytecodePatch(
    name = "Disable Media Player Release",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/MediaPlayer;",
            setOf("reset", "release"),
        )
        if (patched > 0) logger.info("Disable Media Player Release: neutralized $patched call(s)")
        else logger.warning("Disable Media Player Release: no matching calls found. No changes applied.")
    }
}
