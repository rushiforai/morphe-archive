package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewJavaScriptPatch = bytecodePatch(
    name = "Disable WebView JavaScript",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setJavaScriptEnabled"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView JavaScript: disabled $patched setter call(s)")
        else logger.warning("Disable WebView JavaScript: no matching setters found. No changes applied.")
    }
}
