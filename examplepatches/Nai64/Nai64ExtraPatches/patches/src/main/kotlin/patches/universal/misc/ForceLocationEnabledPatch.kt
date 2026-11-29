package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val forceLocationEnabledPatch = bytecodePatch(
    name = "Force Location Enabled",
    default = false,
) {
    category("Force")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = foldBooleanGetterConst(
            "Landroid/location/LocationManager;",
            setOf("isLocationEnabled"),
            true,
        )
        if (patched > 0) logger.info("Force Location Enabled: applied $patched change(s)")
        else logger.warning("Force Location Enabled: no matching call sites found. No changes applied.")
    }
}
