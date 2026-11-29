package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockFlurryPatch = bytecodePatch(
    name = "Block Flurry",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var count = 0
        if (safeEarlyReturnFingerprint(FlurryLogEventFingerprint)) count++
        if (count > 0) logger.info("Block Flurry: neutralized $count method(s)")
        else logger.warning("Block Flurry: no matching methods found. No changes applied.")
    }
}
