package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableDialogShowPatch = bytecodePatch(
    name = "Disable Dialog Show",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/Dialog;",
            setOf("show"),
        )
        if (patched > 0) logger.info("Disable Dialog Show: neutralized $patched call(s)")
        else logger.warning("Disable Dialog Show: no matching calls found. No changes applied.")
    }
}
