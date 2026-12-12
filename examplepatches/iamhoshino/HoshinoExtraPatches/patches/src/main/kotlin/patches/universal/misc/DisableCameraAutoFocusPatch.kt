package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableCameraAutoFocusPatch = bytecodePatch(
    name = "Disable Camera Auto Focus",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/hardware/Camera;",
            setOf("autoFocus", "cancelAutoFocus"),
        )
        if (patched > 0) logger.info("Disable Camera Auto Focus: applied $patched change(s)")
        else logger.warning("Disable Camera Auto Focus: no matching call sites found. No changes applied.")
    }
}
