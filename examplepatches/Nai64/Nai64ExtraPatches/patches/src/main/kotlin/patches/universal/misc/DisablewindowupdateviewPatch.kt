package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewindowupdateviewPatch = bytecodePatch(
    name = "Disable Window Update View",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/view/WindowManager;",
            setOf("updateViewLayout"),
        )
        if (patched > 0) logger.info("Disable Window Update View: neutralized $patched call(s)")
        else logger.warning("Disable Window Update View: no matching calls found. No changes applied.")
    }
}
