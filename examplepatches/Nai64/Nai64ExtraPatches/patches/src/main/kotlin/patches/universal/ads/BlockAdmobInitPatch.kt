package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockAdmobInitPatch = bytecodePatch(
    name = "Block AdMob Init",
    description = "Neutralizes this SDK's entry points so its calls do nothing.",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(AdMobInitFingerprint)
        if (patched > 0) logger.info("Block AdMob Init: blocked $patched method(s)")
        else logger.warning("Block AdMob Init: no matching methods found. No changes applied.")
    }
}
