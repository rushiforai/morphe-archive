package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockAmplitudePatch = bytecodePatch(
    name = "Block Amplitude Analytics",
    description = "Neutralizes analytics calls so usage events never reach the vendor.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var count = 0
        if (safeEarlyReturnFingerprint(AmplitudeLogEventFingerprint)) count++
        if (count > 0) logger.info("Block Amplitude: neutralized $count method(s)")
        else logger.warning("Block Amplitude: no matching methods found. No changes applied.")
    }
}
