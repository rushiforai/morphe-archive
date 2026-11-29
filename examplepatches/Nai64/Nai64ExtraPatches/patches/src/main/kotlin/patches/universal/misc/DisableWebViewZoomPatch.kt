package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewZoomPatch = bytecodePatch(
    name = "Disable WebView Zoom",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setBuiltInZoomControls"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView Zoom: disabled $patched setter call(s)")
        else logger.warning("Disable WebView Zoom: no matching setters found. No changes applied.")
    }
}
