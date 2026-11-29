package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockSegmentPatch = bytecodePatch(
    name = "Block Segment",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var count = 0
        if (safeEarlyReturnFingerprint(SegmentTrackFingerprint)) count++
        if (count > 0) logger.info("Block Segment: neutralized $count method(s)")
        else logger.warning("Block Segment: no matching methods found. No changes applied.")
    }
}
