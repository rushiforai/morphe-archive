package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockBannerAdsPatch = bytecodePatch(
    name = "Block Banner Ads",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Ads")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(ShowBannerFingerprint)
        if (patched > 0) logger.info("Block Banner Ads: blocked $patched method(s)")
        else logger.warning("Block Banner Ads: no matching methods found. No changes applied.")
    }
}
