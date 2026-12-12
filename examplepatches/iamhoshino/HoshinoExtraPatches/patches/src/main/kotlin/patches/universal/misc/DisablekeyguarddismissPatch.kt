package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablekeyguarddismissPatch = bytecodePatch(
    name = "Disable Keyguard Dismiss",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/keyguard/KeyguardManager;",
            setOf("requestDismissKeyguard"),
        )
        if (patched > 0) logger.info("Disable Keyguard Dismiss: neutralized $patched call(s)")
        else logger.warning("Disable Keyguard Dismiss: no matching calls found. No changes applied.")
    }
}
