package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableMediaSessionUpdatesPatch = bytecodePatch(
    name = "Disable Media Session Updates",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/session/MediaSession;",
            setOf("setMetadata", "setPlaybackState", "setActive"),
        )
        if (patched > 0) logger.info("Disable Media Session Updates: neutralized $patched call(s)")
        else logger.warning("Disable Media Session Updates: no matching calls found. No changes applied.")
    }
}
