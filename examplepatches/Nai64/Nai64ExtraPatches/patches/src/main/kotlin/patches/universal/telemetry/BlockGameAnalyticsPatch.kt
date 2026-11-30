package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockGameAnalyticsPatch = bytecodePatch(
    name = "Block GameAnalytics Events",
    description = "Neutralizes analytics calls so usage events never reach the vendor.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var count = 0
        if (safeEarlyReturnFingerprint(GameAnalyticsInitializeFingerprint)) count++
        if (safeEarlyReturnFingerprint(GameAnalyticsInitializeNoArgFingerprint)) count++
        if (safeEarlyReturnFingerprint(GameAnalyticsDesignEventFingerprint)) count++
        if (count > 0) logger.info("Block GameAnalytics: neutralized $count method(s)")
        else logger.warning("Block GameAnalytics: no matching methods found. No changes applied.")
    }
}
