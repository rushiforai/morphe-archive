package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockSentryPatch = bytecodePatch(
    name = "Block Sentry Error Reports",
    description = "Neutralizes crash and error reporting calls so stack traces never upload.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lio/sentry" to "Sentry"),
            setOf(
    "init", "start", "launch", "register", "setup", "configure", "initialize",
    "send", "reportException", "logException",
),
            setOf(
    "send", "reportException", "logException", "logMessage", "start",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Sentry: neutralized $count method(s)")
        else logger.warning("Block Sentry: no matching SDK methods found. No changes applied.")
    }
}
