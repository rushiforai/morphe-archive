package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableAlarmSchedulingPatch = bytecodePatch(
    name = "Disable Alarm Scheduling",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/AlarmManager;",
            setOf("set", "setExact", "setExactAndAllowWhileIdle", "setRepeating", "setInexactRepeating"),
        )
        if (patched > 0) logger.info("Disable Alarm Scheduling: neutralized $patched call(s)")
        else logger.warning("Disable Alarm Scheduling: no matching calls found. No changes applied.")
    }
}
