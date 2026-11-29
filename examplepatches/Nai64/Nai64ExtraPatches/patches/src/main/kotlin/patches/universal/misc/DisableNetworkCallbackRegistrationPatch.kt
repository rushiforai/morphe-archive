package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableNetworkCallbackRegistrationPatch = bytecodePatch(
    name = "Disable Network Callback Registration",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/net/ConnectivityManager;",
            setOf("registerNetworkCallback", "registerDefaultNetworkCallback"),
        )
        if (patched > 0) logger.info("Disable Network Callback Registration: neutralized $patched call(s)")
        else logger.warning("Disable Network Callback Registration: no matching calls found. No changes applied.")
    }
}
