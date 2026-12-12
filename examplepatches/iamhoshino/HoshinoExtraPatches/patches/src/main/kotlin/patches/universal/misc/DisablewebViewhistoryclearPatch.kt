package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewebViewhistoryclearPatch = bytecodePatch(
    name = "Disable WebView History Clear",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/webkit/WebView;",
            setOf("clearHistory"),
        )
        if (patched > 0) logger.info("Disable WebView History Clear: neutralized $patched call(s)")
        else logger.warning("Disable WebView History Clear: no matching calls found. No changes applied.")
    }
}
