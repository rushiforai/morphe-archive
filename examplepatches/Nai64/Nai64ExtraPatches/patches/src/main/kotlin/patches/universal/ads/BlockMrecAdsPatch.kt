package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockMrecAdsPatch = bytecodePatch(
    name = "Block MREC Ads",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Ads")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(ShowMRecFingerprint)
        if (patched > 0) logger.info("Block MREC Ads: blocked $patched method(s)")
        else logger.warning("Block MREC Ads: no matching methods found. No changes applied.")
    }
}
