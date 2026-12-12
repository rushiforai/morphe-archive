package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablecallanswerPatch = bytecodePatch(
    name = "Disable Call Answer",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/telecom/TelecomManager;",
            setOf("acceptRingingCall"),
        )
        if (patched > 0) logger.info("Disable Call Answer: neutralized $patched call(s)")
        else logger.warning("Disable Call Answer: no matching calls found. No changes applied.")
    }
}
