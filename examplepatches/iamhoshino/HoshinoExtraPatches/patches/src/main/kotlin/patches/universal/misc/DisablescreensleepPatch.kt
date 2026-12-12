package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablescreensleepPatch = bytecodePatch(
    name = "Disable Screen Sleep",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/os/PowerManager;",
            setOf("goToSleep"),
        )
        if (patched > 0) logger.info("Disable Screen Sleep: neutralized $patched call(s)")
        else logger.warning("Disable Screen Sleep: no matching calls found. No changes applied.")
    }
}
