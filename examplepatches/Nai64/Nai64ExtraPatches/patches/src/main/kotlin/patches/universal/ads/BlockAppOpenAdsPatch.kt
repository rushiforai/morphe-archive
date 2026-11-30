package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockAppOpenAdsPatch = bytecodePatch(
    name = "Block App Open Ads",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Ads")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(ShowAppOpenAdFingerprint)
        if (patched > 0) logger.info("Block App Open Ads: blocked $patched method(s)")
        else logger.warning("Block App Open Ads: no matching methods found. No changes applied.")
    }
}
