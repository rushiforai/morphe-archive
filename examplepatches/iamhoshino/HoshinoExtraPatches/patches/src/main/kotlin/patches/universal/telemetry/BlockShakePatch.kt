package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockShakePatch = bytecodePatch(
    name = "Block Shake Crash Reports",
    description = "Neutralizes crash and error reporting calls so stack traces never upload.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/shakebugs" to "Shake"),
            setOf(
    "init", "start", "launch", "register", "setup", "configure", "initialize",
    "send", "reportException", "logException",
),
            setOf(
    "send", "reportException", "logException", "logMessage", "start",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Shake: neutralized $count method(s)")
        else logger.warning("Block Shake: no matching SDK methods found. No changes applied.")
    }
}
