package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableaccountremovalPatch = bytecodePatch(
    name = "Disable Account Removal",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/accounts/AccountManager;",
            setOf("removeAccount"),
        )
        if (patched > 0) logger.info("Disable Account Removal: neutralized $patched call(s)")
        else logger.warning("Disable Account Removal: no matching calls found. No changes applied.")
    }
}
