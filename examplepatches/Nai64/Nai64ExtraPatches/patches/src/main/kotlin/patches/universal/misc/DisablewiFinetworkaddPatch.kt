package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewiFinetworkaddPatch = bytecodePatch(
    name = "Disable WiFi Network Add",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/net/wifi/WifiManager;",
            setOf("addNetwork"),
        )
        if (patched > 0) logger.info("Disable WiFi Network Add: neutralized $patched call(s)")
        else logger.warning("Disable WiFi Network Add: no matching calls found. No changes applied.")
    }
}
