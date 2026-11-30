package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockUnityAdsInitPatch = bytecodePatch(
    name = "Block Unity Ads Init",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(UnityAdsInitFingerprint)
        if (patched > 0) logger.info("Block Unity Ads Init: blocked $patched method(s)")
        else logger.warning("Block Unity Ads Init: no matching methods found. No changes applied.")
    }
}
