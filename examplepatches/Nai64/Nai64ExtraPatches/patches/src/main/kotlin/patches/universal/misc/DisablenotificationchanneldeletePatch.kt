package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablenotificationchanneldeletePatch = bytecodePatch(
    name = "Disable Notification Channel Delete",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/NotificationManager;",
            setOf("deleteNotificationChannel", "deleteNotificationChannelGroup"),
        )
        if (patched > 0) logger.info("Disable Notification Channel Delete: neutralized $patched call(s)")
        else logger.warning("Disable Notification Channel Delete: no matching calls found. No changes applied.")
    }
}
