package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val forceNetworkConnectedPatch = bytecodePatch(
    name = "Force Network Connected",
    default = false,
) {
    category("Force")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = foldBooleanGetterConst(
            "Landroid/net/NetworkInfo;",
            setOf("isConnected", "isAvailable"),
            true,
        )
        if (patched > 0) logger.info("Force Network Connected: applied $patched change(s)")
        else logger.warning("Force Network Connected: no matching call sites found. No changes applied.")
    }
}
