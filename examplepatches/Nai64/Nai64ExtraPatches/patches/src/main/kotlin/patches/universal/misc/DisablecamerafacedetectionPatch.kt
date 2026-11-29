package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablecamerafacedetectionPatch = bytecodePatch(
    name = "Disable Camera Face Detection",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/hardware/Camera;",
            setOf("startFaceDetection", "stopFaceDetection"),
        )
        if (patched > 0) logger.info("Disable Camera Face Detection: neutralized $patched call(s)")
        else logger.warning("Disable Camera Face Detection: no matching calls found. No changes applied.")
    }
}
