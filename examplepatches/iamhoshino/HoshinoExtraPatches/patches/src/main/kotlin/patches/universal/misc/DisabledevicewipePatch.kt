package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disabledevicewipePatch = bytecodePatch(
    name = "Disable Device Wipe",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/admin/DevicePolicyManager;",
            setOf("wipeData"),
        )
        if (patched > 0) logger.info("Disable Device Wipe: neutralized $patched call(s)")
        else logger.warning("Disable Device Wipe: no matching calls found. No changes applied.")
    }
}
