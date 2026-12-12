package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewSavePasswordPatch = bytecodePatch(
    name = "Disable WebView Save Password",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setSavePassword"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView Save Password: disabled $patched setter call(s)")
        else logger.warning("Disable WebView Save Password: no matching setters found. No changes applied.")
    }
}
