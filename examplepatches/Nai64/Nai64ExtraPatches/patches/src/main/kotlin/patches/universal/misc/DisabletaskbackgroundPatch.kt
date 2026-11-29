package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disabletaskbackgroundPatch = bytecodePatch(
    name = "Disable Task Background",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/ActivityManager;",
            setOf("moveTaskToBack"),
        )
        if (patched > 0) logger.info("Disable Task Background: neutralized $patched call(s)")
        else logger.warning("Disable Task Background: no matching calls found. No changes applied.")
    }
}
