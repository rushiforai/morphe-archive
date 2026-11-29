package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablecameraflashPatch = bytecodePatch(
    name = "Disable Camera Flash",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/hardware/Camera\$Parameters;",
            setOf("setFlashMode"),
        )
        if (patched > 0) logger.info("Disable Camera Flash: neutralized $patched call(s)")
        else logger.warning("Disable Camera Flash: no matching calls found. No changes applied.")
    }
}
