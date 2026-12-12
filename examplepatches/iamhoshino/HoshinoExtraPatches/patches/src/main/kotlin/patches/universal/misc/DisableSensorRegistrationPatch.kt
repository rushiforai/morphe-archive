package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableSensorRegistrationPatch = bytecodePatch(
    name = "Disable Sensor Registration",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/hardware/SensorManager;",
            setOf("registerListener"),
        )
        if (patched > 0) logger.info("Disable Sensor Registration: neutralized $patched call(s)")
        else logger.warning("Disable Sensor Registration: no matching calls found. No changes applied.")
    }
}
