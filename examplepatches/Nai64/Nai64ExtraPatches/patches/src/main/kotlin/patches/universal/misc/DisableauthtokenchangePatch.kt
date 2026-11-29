package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableauthtokenchangePatch = bytecodePatch(
    name = "Disable Auth Token Change",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/accounts/AccountManager;",
            setOf("invalidateAuthToken", "setAuthToken"),
        )
        if (patched > 0) logger.info("Disable Auth Token Change: neutralized $patched call(s)")
        else logger.warning("Disable Auth Token Change: no matching calls found. No changes applied.")
    }
}
