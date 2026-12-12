package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablelocationsingleupdatePatch = bytecodePatch(
    name = "Disable Location Single Update",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/location/LocationManager;",
            setOf("requestSingleUpdate"),
        )
        if (patched > 0) logger.info("Disable Location Single Update: neutralized $patched call(s)")
        else logger.warning("Disable Location Single Update: no matching calls found. No changes applied.")
    }
}
