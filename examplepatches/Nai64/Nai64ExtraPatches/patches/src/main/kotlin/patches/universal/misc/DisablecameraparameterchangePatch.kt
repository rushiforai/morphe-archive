package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablecameraparameterchangePatch = bytecodePatch(
    name = "Disable Camera Parameter Change",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/hardware/Camera;",
            setOf("setParameters"),
        )
        if (patched > 0) logger.info("Disable Camera Parameter Change: neutralized $patched call(s)")
        else logger.warning("Disable Camera Parameter Change: no matching calls found. No changes applied.")
    }
}
