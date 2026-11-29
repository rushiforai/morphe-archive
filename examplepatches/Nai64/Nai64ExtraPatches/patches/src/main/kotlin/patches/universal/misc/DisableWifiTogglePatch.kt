package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWifiTogglePatch = bytecodePatch(
    name = "Disable WiFi Toggle",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/net/wifi/WifiManager;",
            setOf("setWifiEnabled"),
        )
        if (patched > 0) logger.info("Disable WiFi Toggle: neutralized $patched call(s)")
        else logger.warning("Disable WiFi Toggle: no matching calls found. No changes applied.")
    }
}
