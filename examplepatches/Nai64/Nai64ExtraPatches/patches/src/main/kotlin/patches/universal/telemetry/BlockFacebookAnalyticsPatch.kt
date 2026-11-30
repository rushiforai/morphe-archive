package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockFacebookAnalyticsPatch = bytecodePatch(
    name = "Block Facebook Analytics Events",
    description = "Neutralizes analytics calls so usage events never reach the vendor.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var count = 0
        if (safeEarlyReturnFingerprint(FacebookLogEventFingerprint)) count++
        if (count > 0) logger.info("Block Facebook Analytics: neutralized $count method(s)")
        else logger.warning("Block Facebook Analytics: no matching methods found. No changes applied.")
    }
}
