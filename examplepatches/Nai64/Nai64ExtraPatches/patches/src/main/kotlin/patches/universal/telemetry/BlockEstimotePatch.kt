package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockEstimotePatch = bytecodePatch(
    name = "Block Estimote Beacon Tracking",
    description = "Neutralizes location tracking calls so movement and beacons are not reported.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/estimote" to "Estimote"),
            setOf(
    "initialize", "init", "start", "register", "setup", "configure",
),
            setOf(
    "start", "startTracking", "track", "sendLocation", "onLocationChanged",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Estimote: neutralized $count method(s)")
        else logger.warning("Block Estimote: no matching SDK methods found. No changes applied.")
    }
}
