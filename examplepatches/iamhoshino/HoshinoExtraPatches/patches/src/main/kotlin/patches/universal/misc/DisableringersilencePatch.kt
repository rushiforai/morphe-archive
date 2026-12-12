package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableringersilencePatch = bytecodePatch(
    name = "Disable Ringer Silence",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/telecom/TelecomManager;",
            setOf("silenceRinger"),
        )
        if (patched > 0) logger.info("Disable Ringer Silence: neutralized $patched call(s)")
        else logger.warning("Disable Ringer Silence: no matching calls found. No changes applied.")
    }
}
