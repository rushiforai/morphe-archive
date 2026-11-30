package patches.universal.ads

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockChartboostInitPatch = bytecodePatch(
    name = "Block Chartboost Init",
    description = "Neutralizes this SDK's entry points so its calls do nothing.",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = killVoidFingerprint(ChartboostInitFingerprint)
        if (patched > 0) logger.info("Block Chartboost Init: blocked $patched method(s)")
        else logger.warning("Block Chartboost Init: no matching methods found. No changes applied.")
    }
}
