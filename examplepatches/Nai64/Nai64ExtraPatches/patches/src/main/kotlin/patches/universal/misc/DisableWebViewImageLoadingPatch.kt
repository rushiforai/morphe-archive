package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewImageLoadingPatch = bytecodePatch(
    name = "Disable WebView Image Loading",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setLoadsImagesAutomatically"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView Image Loading: disabled $patched setter call(s)")
        else logger.warning("Disable WebView Image Loading: no matching setters found. No changes applied.")
    }
}
