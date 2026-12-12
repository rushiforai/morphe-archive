package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableWebViewLoadPatch = bytecodePatch(
    name = "Disable WebView Load",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/webkit/WebView;",
            setOf("loadUrl", "loadData", "loadDataWithBaseURL"),
        )
        if (patched > 0) logger.info("Disable WebView Load: neutralized $patched call(s)")
        else logger.warning("Disable WebView Load: no matching calls found. No changes applied.")
    }
}
