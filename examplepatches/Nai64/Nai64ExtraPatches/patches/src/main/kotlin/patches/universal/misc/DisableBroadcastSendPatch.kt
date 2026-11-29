package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableBroadcastSendPatch = bytecodePatch(
    name = "Disable Broadcast Send",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/content/Context;",
            setOf("sendBroadcast", "sendOrderedBroadcast", "sendStickyBroadcast"),
        )
        if (patched > 0) logger.info("Disable Broadcast Send: neutralized $patched call(s)")
        else logger.warning("Disable Broadcast Send: no matching calls found. No changes applied.")
    }
}
