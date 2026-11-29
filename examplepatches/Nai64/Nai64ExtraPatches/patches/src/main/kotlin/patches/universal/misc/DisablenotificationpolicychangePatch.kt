package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablenotificationpolicychangePatch = bytecodePatch(
    name = "Disable Notification Policy Change",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/NotificationManager;",
            setOf("setNotificationPolicy"),
        )
        if (patched > 0) logger.info("Disable Notification Policy Change: neutralized $patched call(s)")
        else logger.warning("Disable Notification Policy Change: no matching calls found. No changes applied.")
    }
}
