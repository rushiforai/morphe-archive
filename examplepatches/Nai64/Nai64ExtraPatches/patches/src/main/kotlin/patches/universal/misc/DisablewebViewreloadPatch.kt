package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewebViewreloadPatch = bytecodePatch(
    name = "Disable WebView Reload",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/webkit/WebView;",
            setOf("reload"),
        )
        if (patched > 0) logger.info("Disable WebView Reload: neutralized $patched call(s)")
        else logger.warning("Disable WebView Reload: no matching calls found. No changes applied.")
    }
}
