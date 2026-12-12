package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockAppsflyerPatch = bytecodePatch(
    name = "Block AppsFlyer Attribution",
    description = "Neutralizes attribution calls so installs and opens are never credited.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var count = 0
        if (safeEarlyReturnFingerprint(AppsFlyerStartFingerprint)) count++
        if (safeEarlyReturnFingerprint(AppsFlyerLogEventFingerprint)) count++
        if (count > 0) logger.info("Block AppsFlyer: neutralized $count method(s)")
        else logger.warning("Block AppsFlyer: no matching methods found. No changes applied.")
    }
}
