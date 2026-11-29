package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disabledownloadmanagerremovePatch = bytecodePatch(
    name = "Disable Download Manager Remove",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/DownloadManager;",
            setOf("remove"),
        )
        if (patched > 0) logger.info("Disable Download Manager Remove: neutralized $patched call(s)")
        else logger.warning("Disable Download Manager Remove: no matching calls found. No changes applied.")
    }
}
