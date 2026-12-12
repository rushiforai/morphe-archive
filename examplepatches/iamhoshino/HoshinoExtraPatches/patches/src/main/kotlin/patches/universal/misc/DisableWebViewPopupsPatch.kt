package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewPopupsPatch = bytecodePatch(
    name = "Disable WebView Popups",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setJavaScriptCanOpenWindowsAutomatically", "setSupportMultipleWindows"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView Popups: disabled $patched setter call(s)")
        else logger.warning("Disable WebView Popups: no matching setters found. No changes applied.")
    }
}
