package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablefingerprintauthenticationPatch = bytecodePatch(
    name = "Disable Fingerprint Authentication",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/hardware/fingerprint/FingerprintManager;",
            setOf("authenticate"),
        )
        if (patched > 0) logger.info("Disable Fingerprint Authentication: neutralized $patched call(s)")
        else logger.warning("Disable Fingerprint Authentication: no matching calls found. No changes applied.")
    }
}
