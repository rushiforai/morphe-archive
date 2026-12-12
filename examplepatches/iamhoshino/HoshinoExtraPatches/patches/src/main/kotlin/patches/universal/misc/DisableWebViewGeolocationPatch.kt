package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewGeolocationPatch = bytecodePatch(
    name = "Disable WebView Geolocation",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setGeolocationEnabled"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView Geolocation: disabled $patched setter call(s)")
        else logger.warning("Disable WebView Geolocation: no matching setters found. No changes applied.")
    }
}
