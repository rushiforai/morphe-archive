package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockRewardedAdsPatch = bytecodePatch(
    name = "Block Rewarded Ads",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Ads")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(ShowRewardedAdFingerprint)
        if (patched > 0) logger.info("Block Rewarded Ads: blocked $patched method(s)")
        else logger.warning("Block Rewarded Ads: no matching methods found. No changes applied.")
    }
}
