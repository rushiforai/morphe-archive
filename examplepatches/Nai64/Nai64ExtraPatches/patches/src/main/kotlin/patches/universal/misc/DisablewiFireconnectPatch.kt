package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewiFireconnectPatch = bytecodePatch(
    name = "Disable WiFi Reconnect",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/net/wifi/WifiManager;",
            setOf("reconnect", "reconnectAndSave"),
        )
        if (patched > 0) logger.info("Disable WiFi Reconnect: neutralized $patched call(s)")
        else logger.warning("Disable WiFi Reconnect: no matching calls found. No changes applied.")
    }
}
