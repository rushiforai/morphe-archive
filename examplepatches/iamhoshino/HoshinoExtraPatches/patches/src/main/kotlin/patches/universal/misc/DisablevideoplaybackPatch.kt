package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablevideoplaybackPatch = bytecodePatch(
    name = "Disable Video Playback",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/widget/VideoView;",
            setOf("start", "pause", "seekTo"),
        )
        if (patched > 0) logger.info("Disable Video Playback: neutralized $patched call(s)")
        else logger.warning("Disable Video Playback: no matching calls found. No changes applied.")
    }
}
