package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewakelockreleasePatch = bytecodePatch(
    name = "Disable Wake Lock Release",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/os/PowerManager\$WakeLock;",
            setOf("release"),
        )
        if (patched > 0) logger.info("Disable Wake Lock Release: neutralized $patched call(s)")
        else logger.warning("Disable Wake Lock Release: no matching calls found. No changes applied.")
    }
}
