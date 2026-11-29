package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewInitialFocusPatch = bytecodePatch(
    name = "Disable WebView Initial Focus",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceWebViewBoolean(
            "Landroid/webkit/WebSettings;",
            setOf("setNeedInitialFocus"),
            false,
        )
        if (patched > 0) logger.info("Disable WebView Initial Focus: disabled $patched setter call(s)")
        else logger.warning("Disable WebView Initial Focus: no matching setters found. No changes applied.")
    }
}
