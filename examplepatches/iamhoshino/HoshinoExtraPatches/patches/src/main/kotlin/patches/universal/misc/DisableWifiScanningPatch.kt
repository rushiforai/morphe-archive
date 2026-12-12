package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWifiScanningPatch = bytecodePatch(
    name = "Disable WiFi Scanning",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/net/wifi/WifiManager;",
            setOf("startScan"),
        )
        if (patched > 0) logger.info("Disable WiFi Scanning: neutralized $patched call(s)")
        else logger.warning("Disable WiFi Scanning: no matching calls found. No changes applied.")
    }
}
