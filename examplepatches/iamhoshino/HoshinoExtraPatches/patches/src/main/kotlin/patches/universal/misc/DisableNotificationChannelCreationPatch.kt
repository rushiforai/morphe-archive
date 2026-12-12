package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableNotificationChannelCreationPatch = bytecodePatch(
    name = "Disable Notification Channel Creation",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/NotificationManager;",
            setOf("createNotificationChannel", "createNotificationChannelGroup"),
        )
        if (patched > 0) logger.info("Disable Notification Channel Creation: neutralized $patched call(s)")
        else logger.warning("Disable Notification Channel Creation: no matching calls found. No changes applied.")
    }
}
