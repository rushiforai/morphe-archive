package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockMaxInitPatch = bytecodePatch(
    name = "Block MAX Init",
    description = "Neutralizes this SDK's entry points so its calls do nothing.",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(MaxInitSdkFingerprint)
        if (patched > 0) logger.info("Block MAX Init: blocked $patched method(s)")
        else logger.warning("Block MAX Init: no matching methods found. No changes applied.")
    }
}
