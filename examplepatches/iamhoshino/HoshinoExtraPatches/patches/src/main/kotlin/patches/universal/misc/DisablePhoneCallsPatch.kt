package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablePhoneCallsPatch = bytecodePatch(
    name = "Disable Phone Calls",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/telecom/TelecomManager;",
            setOf("placeCall", "endCall"),
        )
        if (patched > 0) logger.info("Disable Phone Calls: neutralized $patched call(s)")
        else logger.warning("Disable Phone Calls: no matching calls found. No changes applied.")
    }
}
