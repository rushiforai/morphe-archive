package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablenetworkcallbackunregisterPatch = bytecodePatch(
    name = "Disable Network Callback Unregister",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/net/ConnectivityManager;",
            setOf("unregisterNetworkCallback"),
        )
        if (patched > 0) logger.info("Disable Network Callback Unregister: neutralized $patched call(s)")
        else logger.warning("Disable Network Callback Unregister: no matching calls found. No changes applied.")
    }
}
