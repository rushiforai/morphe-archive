package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewOffscreenPreRasterPatch = bytecodePatch(
    name = "Disable WebView Offscreen Pre-Raster",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setOffscreenPreRaster"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView Offscreen Pre-Raster: disabled $patched setter call(s)")
        else logger.warning("Disable WebView Offscreen Pre-Raster: no matching setters found. No changes applied.")
    }
}
