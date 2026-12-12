package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableForegroundServiceStartPatch = bytecodePatch(
    name = "Disable Foreground Service Start",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/content/Context;",
            setOf("startForegroundService"),
        )
        if (patched > 0) logger.info("Disable Foreground Service Start: neutralized $patched call(s)")
        else logger.warning("Disable Foreground Service Start: no matching calls found. No changes applied.")
    }
}
