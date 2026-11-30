package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockLeanplumPatch = bytecodePatch(
    name = "Block Leanplum Analytics",
    description = "Neutralizes analytics calls so usage events never reach the vendor.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/leanplum" to "Leanplum"),
            setOf(
    "init", "start", "integrate", "register", "setup", "configure", "initialize",
),
            setOf(
    "track", "trackEvent", "tagEvent", "tagScreen", "recordEvent", "dispatch",
    "setUserId", "setUserAttributes", "openSession", "closeSession", "upload",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Leanplum: neutralized $count method(s)")
        else logger.warning("Block Leanplum: no matching SDK methods found. No changes applied.")
    }
}
