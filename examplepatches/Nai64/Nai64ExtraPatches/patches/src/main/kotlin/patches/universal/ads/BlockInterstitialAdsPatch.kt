package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockInterstitialAdsPatch = bytecodePatch(
    name = "Block Interstitial Ads",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Ads")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(ShowInterstitialFingerprint)
        if (patched > 0) logger.info("Block Interstitial Ads: blocked $patched method(s)")
        else logger.warning("Block Interstitial Ads: no matching methods found. No changes applied.")
    }
}
