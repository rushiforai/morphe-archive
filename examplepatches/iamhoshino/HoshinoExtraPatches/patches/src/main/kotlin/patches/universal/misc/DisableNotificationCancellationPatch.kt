package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableNotificationCancellationPatch = bytecodePatch(
    name = "Disable Notification Cancellation",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/NotificationManager;",
            setOf("cancel", "cancelAll"),
        )
        if (patched > 0) logger.info("Disable Notification Cancellation: neutralized $patched call(s)")
        else logger.warning("Disable Notification Cancellation: no matching calls found. No changes applied.")
    }
}
