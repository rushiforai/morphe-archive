package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableMediaPlaybackPatch = bytecodePatch(
    name = "Disable Media Playback",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/MediaPlayer;",
            setOf("start", "prepare", "prepareAsync"),
        )
        if (patched > 0) logger.info("Disable Media Playback: neutralized $patched call(s)")
        else logger.warning("Disable Media Playback: no matching calls found. No changes applied.")
    }
}
