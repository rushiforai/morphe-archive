package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewindowremoveviewPatch = bytecodePatch(
    name = "Disable Window Remove View",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/view/WindowManager;",
            setOf("removeView"),
        )
        if (patched > 0) logger.info("Disable Window Remove View: neutralized $patched call(s)")
        else logger.warning("Disable Window Remove View: no matching calls found. No changes applied.")
    }
}
