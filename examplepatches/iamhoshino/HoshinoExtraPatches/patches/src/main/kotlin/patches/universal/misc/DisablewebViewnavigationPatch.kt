package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewebViewnavigationPatch = bytecodePatch(
    name = "Disable WebView Navigation",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/webkit/WebView;",
            setOf("goBack", "goForward"),
        )
        if (patched > 0) logger.info("Disable WebView Navigation: neutralized $patched call(s)")
        else logger.warning("Disable WebView Navigation: no matching calls found. No changes applied.")
    }
}
