package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockRadarPatch = bytecodePatch(
    name = "Block Radar Location Tracking",
    description = "Neutralizes location tracking calls so movement and beacons are not reported.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lio/radar" to "Radar"),
            setOf(
    "initialize", "init", "start", "register", "setup", "configure",
),
            setOf(
    "start", "startTracking", "track", "sendLocation", "onLocationChanged",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Radar: neutralized $count method(s)")
        else logger.warning("Block Radar: no matching SDK methods found. No changes applied.")
    }
}
