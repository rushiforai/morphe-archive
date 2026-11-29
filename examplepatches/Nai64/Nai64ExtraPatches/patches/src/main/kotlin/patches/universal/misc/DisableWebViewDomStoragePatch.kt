package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewDomStoragePatch = bytecodePatch(
    name = "Disable WebView DOM Storage",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setDomStorageEnabled", "setDatabaseEnabled"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView DOM Storage: disabled $patched setter call(s)")
        else logger.warning("Disable WebView DOM Storage: no matching setters found. No changes applied.")
    }
}
