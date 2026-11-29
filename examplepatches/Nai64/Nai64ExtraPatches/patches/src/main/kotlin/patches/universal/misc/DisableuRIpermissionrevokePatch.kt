package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableuRIpermissionrevokePatch = bytecodePatch(
    name = "Disable URI Permission Revoke",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/content/Context;",
            setOf("revokeUriPermission"),
        )
        if (patched > 0) logger.info("Disable URI Permission Revoke: neutralized $patched call(s)")
        else logger.warning("Disable URI Permission Revoke: no matching calls found. No changes applied.")
    }
}
