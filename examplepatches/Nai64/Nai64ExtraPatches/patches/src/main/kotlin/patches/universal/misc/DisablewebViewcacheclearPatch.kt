package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablewebViewcacheclearPatch = bytecodePatch(
    name = "Disable WebView Cache Clear",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/webkit/WebView;",
            setOf("clearCache"),
        )
        if (patched > 0) logger.info("Disable WebView Cache Clear: neutralized $patched call(s)")
        else logger.warning("Disable WebView Cache Clear: no matching calls found. No changes applied.")
    }
}
