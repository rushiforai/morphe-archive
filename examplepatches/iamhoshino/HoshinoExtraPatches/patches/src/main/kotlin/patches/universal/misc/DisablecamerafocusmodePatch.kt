package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablecamerafocusmodePatch = bytecodePatch(
    name = "Disable Camera Focus Mode",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/hardware/Camera\$Parameters;",
            setOf("setFocusMode"),
        )
        if (patched > 0) logger.info("Disable Camera Focus Mode: neutralized $patched call(s)")
        else logger.warning("Disable Camera Focus Mode: no matching calls found. No changes applied.")
    }
}
