package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockMytargetInitPatch = bytecodePatch(
    name = "Block MyTarget Init",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(MyTargetInitFingerprint)
        if (patched > 0) logger.info("Block MyTarget Init: blocked $patched method(s)")
        else logger.warning("Block MyTarget Init: no matching methods found. No changes applied.")
    }
}
