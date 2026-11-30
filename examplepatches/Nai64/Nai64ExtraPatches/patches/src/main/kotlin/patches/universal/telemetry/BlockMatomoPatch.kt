package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockMatomoPatch = bytecodePatch(
    name = "Block Matomo Analytics",
    description = "Neutralizes analytics calls so usage events never reach the vendor.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lorg/matomo" to "Matomo"),
            setOf(
    "init", "start", "integrate", "register", "setup", "configure", "initialize",
),
            setOf(
    "track", "trackEvent", "tagEvent", "tagScreen", "recordEvent", "dispatch",
    "setUserId", "setUserAttributes", "openSession", "closeSession", "upload",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Matomo: neutralized $count method(s)")
        else logger.warning("Block Matomo: no matching SDK methods found. No changes applied.")
    }
}
