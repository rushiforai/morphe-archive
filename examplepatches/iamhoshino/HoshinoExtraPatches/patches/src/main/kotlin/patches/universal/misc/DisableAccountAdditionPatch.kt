package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableAccountAdditionPatch = bytecodePatch(
    name = "Disable Account Addition",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/accounts/AccountManager;",
            setOf("addAccount", "addAccountExplicitly"),
        )
        if (patched > 0) logger.info("Disable Account Addition: applied $patched change(s)")
        else logger.warning("Disable Account Addition: no matching call sites found. No changes applied.")
    }
}
