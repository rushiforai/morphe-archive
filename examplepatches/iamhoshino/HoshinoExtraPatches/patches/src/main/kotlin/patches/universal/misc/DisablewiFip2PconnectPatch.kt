package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewiFip2PconnectPatch = bytecodePatch(
    name = "Disable WiFi P2P Connect",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/net/wifi/p2p/WifiP2pManager;",
            setOf("connect", "requestPeers"),
        )
        if (patched > 0) logger.info("Disable WiFi P2P Connect: neutralized $patched call(s)")
        else logger.warning("Disable WiFi P2P Connect: no matching calls found. No changes applied.")
    }
}
