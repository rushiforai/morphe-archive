package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableMediaScannerScanPatch = bytecodePatch(
    name = "Disable Media Scanner Scan",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/MediaScannerConnection;",
            setOf("scanFile"),
        )
        if (patched > 0) logger.info("Disable Media Scanner Scan: applied $patched change(s)")
        else logger.warning("Disable Media Scanner Scan: no matching call sites found. No changes applied.")
    }
}
