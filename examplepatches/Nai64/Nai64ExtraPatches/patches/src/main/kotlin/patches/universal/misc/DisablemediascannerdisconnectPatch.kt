package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablemediascannerdisconnectPatch = bytecodePatch(
    name = "Disable Media Scanner Disconnect",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/MediaScannerConnection;",
            setOf("disconnect"),
        )
        if (patched > 0) logger.info("Disable Media Scanner Disconnect: neutralized $patched call(s)")
        else logger.warning("Disable Media Scanner Disconnect: no matching calls found. No changes applied.")
    }
}
