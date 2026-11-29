package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablepowerrebootPatch = bytecodePatch(
    name = "Disable Power Reboot",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/os/PowerManager;",
            setOf("reboot"),
        )
        if (patched > 0) logger.info("Disable Power Reboot: neutralized $patched call(s)")
        else logger.warning("Disable Power Reboot: no matching calls found. No changes applied.")
    }
}
