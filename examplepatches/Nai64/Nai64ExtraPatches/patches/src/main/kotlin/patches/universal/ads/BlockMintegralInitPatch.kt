package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockMintegralInitPatch = bytecodePatch(
    name = "Block Mintegral Init",
    description = "Neutralizes this SDK's entry points so its calls do nothing.",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(MintegralInitFingerprint)
        if (patched > 0) logger.info("Block Mintegral Init: blocked $patched method(s)")
        else logger.warning("Block Mintegral Init: no matching methods found. No changes applied.")
    }
}
