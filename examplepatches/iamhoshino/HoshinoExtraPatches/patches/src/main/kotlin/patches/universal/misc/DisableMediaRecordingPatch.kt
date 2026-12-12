package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableMediaRecordingPatch = bytecodePatch(
    name = "Disable Media Recording",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/MediaRecorder;",
            setOf("start", "stop"),
        )
        if (patched > 0) logger.info("Disable Media Recording: neutralized $patched call(s)")
        else logger.warning("Disable Media Recording: no matching calls found. No changes applied.")
    }
}
