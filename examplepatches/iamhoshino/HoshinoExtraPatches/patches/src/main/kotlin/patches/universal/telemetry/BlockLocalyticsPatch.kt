package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockLocalyticsPatch = bytecodePatch(
    name = "Block Localytics Analytics",
    description = "Neutralizes analytics calls so usage events never reach the vendor.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/localytics" to "Localytics"),
            setOf(
    "init", "start", "integrate", "register", "setup", "configure", "initialize",
),
            setOf(
    "track", "trackEvent", "tagEvent", "tagScreen", "recordEvent", "dispatch",
    "setUserId", "setUserAttributes", "openSession", "closeSession", "upload",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Localytics: neutralized $count method(s)")
        else logger.warning("Block Localytics: no matching SDK methods found. No changes applied.")
    }
}
