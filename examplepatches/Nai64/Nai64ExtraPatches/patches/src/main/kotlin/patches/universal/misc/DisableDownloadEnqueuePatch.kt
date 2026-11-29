package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableDownloadEnqueuePatch = bytecodePatch(
    name = "Disable Download Enqueue",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/DownloadManager;",
            setOf("enqueue"),
        )
        if (patched > 0) logger.info("Disable Download Enqueue: neutralized $patched call(s)")
        else logger.warning("Disable Download Enqueue: no matching calls found. No changes applied.")
    }
}
