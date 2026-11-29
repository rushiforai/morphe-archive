package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablemediasessioncallbackPatch = bytecodePatch(
    name = "Disable Media Session Callback",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/session/MediaSession;",
            setOf("setCallback"),
        )
        if (patched > 0) logger.info("Disable Media Session Callback: neutralized $patched call(s)")
        else logger.warning("Disable Media Session Callback: no matching calls found. No changes applied.")
    }
}
