package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewiFinetworkremovePatch = bytecodePatch(
    name = "Disable WiFi Network Remove",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/net/wifi/WifiManager;",
            setOf("removeNetwork"),
        )
        if (patched > 0) logger.info("Disable WiFi Network Remove: neutralized $patched call(s)")
        else logger.warning("Disable WiFi Network Remove: no matching calls found. No changes applied.")
    }
}
