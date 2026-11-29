package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableprocesskillPatch = bytecodePatch(
    name = "Disable Process Kill",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/ActivityManager;",
            setOf("killBackgroundProcesses", "forceStopPackage"),
        )
        if (patched > 0) logger.info("Disable Process Kill: neutralized $patched call(s)")
        else logger.warning("Disable Process Kill: no matching calls found. No changes applied.")
    }
}
