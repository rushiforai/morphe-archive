package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablemediarecorderreleasePatch = bytecodePatch(
    name = "Disable Media Recorder Release",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/MediaRecorder;",
            setOf("reset", "release"),
        )
        if (patched > 0) logger.info("Disable Media Recorder Release: neutralized $patched call(s)")
        else logger.warning("Disable Media Recorder Release: no matching calls found. No changes applied.")
    }
}
