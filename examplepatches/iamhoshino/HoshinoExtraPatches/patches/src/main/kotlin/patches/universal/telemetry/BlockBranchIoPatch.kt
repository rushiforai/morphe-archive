package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockBranchIoPatch = bytecodePatch(
    name = "Block Branch Attribution",
    description = "Neutralizes attribution calls so installs and opens are never credited.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var count = 0
        if (safeEarlyReturnFingerprint(BranchInitFingerprint)) count++
        if (count > 0) logger.info("Block Branch.io: neutralized $count method(s)")
        else logger.warning("Block Branch.io: no matching methods found. No changes applied.")
    }
}
