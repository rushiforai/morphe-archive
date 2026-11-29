package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablesensorunregistrationPatch = bytecodePatch(
    name = "Disable Sensor Unregistration",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/hardware/SensorManager;",
            setOf("unregisterListener"),
        )
        if (patched > 0) logger.info("Disable Sensor Unregistration: neutralized $patched call(s)")
        else logger.warning("Disable Sensor Unregistration: no matching calls found. No changes applied.")
    }
}
