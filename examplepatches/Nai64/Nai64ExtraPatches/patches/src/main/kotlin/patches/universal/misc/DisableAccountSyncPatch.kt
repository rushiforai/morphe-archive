package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableAccountSyncPatch = bytecodePatch(
    name = "Disable Account Sync",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/content/ContentResolver;",
            setOf("requestSync", "sync"),
        )
        if (patched > 0) logger.info("Disable Account Sync: neutralized $patched call(s)")
        else logger.warning("Disable Account Sync: no matching calls found. No changes applied.")
    }
}
