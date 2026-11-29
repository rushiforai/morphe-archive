package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewWideViewportPatch = bytecodePatch(
    name = "Disable WebView Wide Viewport",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setUseWideViewPort", "setLoadWithOverviewMode"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView Wide Viewport: disabled $patched setter call(s)")
        else logger.warning("Disable WebView Wide Viewport: no matching setters found. No changes applied.")
    }
}
