package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockVungleInitPatch = bytecodePatch(
    name = "Block Vungle Init",
    description = "Neutralizes this SDK's entry points so its calls do nothing.",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(VungleInitFingerprint)
        if (patched > 0) logger.info("Block Vungle Init: blocked $patched method(s)")
        else logger.warning("Block Vungle Init: no matching methods found. No changes applied.")
    }
}
