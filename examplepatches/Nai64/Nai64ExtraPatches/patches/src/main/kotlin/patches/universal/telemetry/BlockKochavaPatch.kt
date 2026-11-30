package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockKochavaPatch = bytecodePatch(
    name = "Block Kochava Attribution",
    description = "Neutralizes attribution calls so installs and opens are never credited.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/kochava" to "Kochava"),
            setOf(
    "init", "initialize", "configure", "start", "register", "setup",
),
            setOf(
    "connect", "eventWithName", "track", "trackEvent", "logEvent", "sendEvent",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Kochava: neutralized $count method(s)")
        else logger.warning("Block Kochava: no matching SDK methods found. No changes applied.")
    }
}
