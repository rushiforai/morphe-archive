package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablebiometricauthenticationPatch = bytecodePatch(
    name = "Disable Biometric Authentication",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroidx/biometric/BiometricPrompt;",
            setOf("authenticate", "cancelAuthentication"),
        )
        if (patched > 0) logger.info("Disable Biometric Authentication: neutralized $patched call(s)")
        else logger.warning("Disable Biometric Authentication: no matching calls found. No changes applied.")
    }
}
