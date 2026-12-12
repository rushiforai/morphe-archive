package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockAdjustPatch = bytecodePatch(
    name = "Block Adjust Attribution",
    description = "Neutralizes attribution calls so installs and opens are never credited.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var count = 0
        if (safeEarlyReturnFingerprint(AdjustOnCreateFingerprint)) count++
        if (safeEarlyReturnFingerprint(AdjustTrackEventFingerprint)) count++
        if (count > 0) logger.info("Block Adjust: neutralized $count method(s)")
        else logger.warning("Block Adjust: no matching methods found. No changes applied.")
    }
}
