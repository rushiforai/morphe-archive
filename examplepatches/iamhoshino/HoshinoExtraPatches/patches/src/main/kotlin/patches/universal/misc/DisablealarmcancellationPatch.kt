package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablealarmcancellationPatch = bytecodePatch(
    name = "Disable Alarm Cancellation",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/AlarmManager;",
            setOf("cancel"),
        )
        if (patched > 0) logger.info("Disable Alarm Cancellation: neutralized $patched call(s)")
        else logger.warning("Disable Alarm Cancellation: no matching calls found. No changes applied.")
    }
}
