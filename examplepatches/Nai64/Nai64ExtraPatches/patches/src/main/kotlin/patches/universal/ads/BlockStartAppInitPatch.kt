package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockStartAppInitPatch = bytecodePatch(
    name = "Block StartApp Init",
    description = "Neutralizes this SDK's entry points so its calls do nothing.",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(StartAppInitFingerprint)
        if (patched > 0) logger.info("Block StartApp Init: blocked $patched method(s)")
        else logger.warning("Block StartApp Init: no matching methods found. No changes applied.")
    }
}
