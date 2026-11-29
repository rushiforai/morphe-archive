package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewZoomSupportPatch = bytecodePatch(
    name = "Disable WebView Zoom Support",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setSupportZoom"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView Zoom Support: disabled $patched setter call(s)")
        else logger.warning("Disable WebView Zoom Support: no matching setters found. No changes applied.")
    }
}
