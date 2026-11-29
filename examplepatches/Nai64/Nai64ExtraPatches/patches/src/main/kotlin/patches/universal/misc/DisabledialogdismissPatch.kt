package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disabledialogdismissPatch = bytecodePatch(
    name = "Disable Dialog Dismiss",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/Dialog;",
            setOf("dismiss", "cancel"),
        )
        if (patched > 0) logger.info("Disable Dialog Dismiss: neutralized $patched call(s)")
        else logger.warning("Disable Dialog Dismiss: no matching calls found. No changes applied.")
    }
}
