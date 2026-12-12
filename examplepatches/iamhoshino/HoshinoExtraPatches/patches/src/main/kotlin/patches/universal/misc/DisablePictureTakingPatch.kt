package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablePictureTakingPatch = bytecodePatch(
    name = "Disable Picture Taking",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/hardware/Camera;",
            setOf("takePicture"),
        )
        if (patched > 0) logger.info("Disable Picture Taking: neutralized $patched call(s)")
        else logger.warning("Disable Picture Taking: no matching calls found. No changes applied.")
    }
}
