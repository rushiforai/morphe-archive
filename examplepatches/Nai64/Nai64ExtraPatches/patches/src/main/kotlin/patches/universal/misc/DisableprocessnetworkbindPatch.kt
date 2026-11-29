package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableprocessnetworkbindPatch = bytecodePatch(
    name = "Disable Process Network Bind",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/net/ConnectivityManager;",
            setOf("bindProcessToNetwork"),
        )
        if (patched > 0) logger.info("Disable Process Network Bind: neutralized $patched call(s)")
        else logger.warning("Disable Process Network Bind: no matching calls found. No changes applied.")
    }
}
