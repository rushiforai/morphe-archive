package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableCameraPreviewPatch = bytecodePatch(
    name = "Disable Camera Preview",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/hardware/Camera;",
            setOf("startPreview", "stopPreview"),
        )
        if (patched > 0) logger.info("Disable Camera Preview: neutralized $patched call(s)")
        else logger.warning("Disable Camera Preview: no matching calls found. No changes applied.")
    }
}
