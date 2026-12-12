package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewSaveFormDataPatch = bytecodePatch(
    name = "Disable WebView Save Form Data",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setSaveFormData"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView Save Form Data: disabled $patched setter call(s)")
        else logger.warning("Disable WebView Save Form Data: no matching setters found. No changes applied.")
    }
}
