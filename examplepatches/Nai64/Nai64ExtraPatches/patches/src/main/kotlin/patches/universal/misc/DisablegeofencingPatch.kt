package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablegeofencingPatch = bytecodePatch(
    name = "Disable Geofencing",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/location/LocationManager;",
            setOf("addGeofence", "removeGeofence"),
        )
        if (patched > 0) logger.info("Disable Geofencing: neutralized $patched call(s)")
        else logger.warning("Disable Geofencing: no matching calls found. No changes applied.")
    }
}
