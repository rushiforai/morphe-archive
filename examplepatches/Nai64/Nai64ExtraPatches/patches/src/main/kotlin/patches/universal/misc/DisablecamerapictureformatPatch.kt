package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablecamerapictureformatPatch = bytecodePatch(
    name = "Disable Camera Picture Format",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/hardware/Camera\$Parameters;",
            setOf("setPictureFormat"),
        )
        if (patched > 0) logger.info("Disable Camera Picture Format: neutralized $patched call(s)")
        else logger.warning("Disable Camera Picture Format: no matching calls found. No changes applied.")
    }
}
