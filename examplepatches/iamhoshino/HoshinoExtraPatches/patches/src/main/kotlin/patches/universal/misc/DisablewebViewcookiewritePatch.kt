package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewebViewcookiewritePatch = bytecodePatch(
    name = "Disable WebView Cookie Write",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/webkit/CookieManager;",
            setOf("setCookie"),
        )
        if (patched > 0) logger.info("Disable WebView Cookie Write: neutralized $patched call(s)")
        else logger.warning("Disable WebView Cookie Write: no matching calls found. No changes applied.")
    }
}
