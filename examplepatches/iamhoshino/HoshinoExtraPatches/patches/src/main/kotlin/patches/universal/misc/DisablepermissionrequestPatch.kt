package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablepermissionrequestPatch = bytecodePatch(
    name = "Disable Permission Request",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/Activity;",
            setOf("requestPermissions"),
        )
        if (patched > 0) logger.info("Disable Permission Request: neutralized $patched call(s)")
        else logger.warning("Disable Permission Request: no matching calls found. No changes applied.")
    }
}
