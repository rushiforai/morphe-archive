package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewContentAccessPatch = bytecodePatch(
    name = "Disable WebView Content Access",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setAllowContentAccess"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView Content Access: disabled $patched setter call(s)")
        else logger.warning("Disable WebView Content Access: no matching setters found. No changes applied.")
    }
}
