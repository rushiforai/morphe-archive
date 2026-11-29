package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewAppCachePatch = bytecodePatch(
    name = "Disable WebView App Cache",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setAppCacheEnabled"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView App Cache: disabled $patched setter call(s)")
        else logger.warning("Disable WebView App Cache: no matching setters found. No changes applied.")
    }
}
