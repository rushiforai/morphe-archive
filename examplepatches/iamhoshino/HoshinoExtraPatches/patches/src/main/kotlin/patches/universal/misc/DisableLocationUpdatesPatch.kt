package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableLocationUpdatesPatch = bytecodePatch(
    name = "Disable Location Updates",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/location/LocationManager;",
            setOf("requestLocationUpdates"),
        )
        if (patched > 0) logger.info("Disable Location Updates: neutralized $patched call(s)")
        else logger.warning("Disable Location Updates: no matching calls found. No changes applied.")
    }
}
