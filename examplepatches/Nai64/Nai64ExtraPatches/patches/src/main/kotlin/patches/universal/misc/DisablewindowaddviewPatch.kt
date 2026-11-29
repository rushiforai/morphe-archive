package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewindowaddviewPatch = bytecodePatch(
    name = "Disable Window Add View",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/view/WindowManager;",
            setOf("addView"),
        )
        if (patched > 0) logger.info("Disable Window Add View: neutralized $patched call(s)")
        else logger.warning("Disable Window Add View: no matching calls found. No changes applied.")
    }
}
