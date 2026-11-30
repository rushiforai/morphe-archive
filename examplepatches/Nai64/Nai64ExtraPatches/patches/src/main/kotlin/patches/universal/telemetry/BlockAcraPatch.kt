package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockAcraPatch = bytecodePatch(
    name = "Block ACRA Crash Reports",
    description = "Neutralizes crash and error reporting calls so stack traces never upload.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lorg/acra" to "ACRA"),
            setOf(
    "init", "start", "launch", "register", "setup", "configure", "initialize",
    "send", "reportException", "logException",
),
            setOf(
    "send", "reportException", "logException", "logMessage", "start",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block ACRA: neutralized $count method(s)")
        else logger.warning("Block ACRA: no matching SDK methods found. No changes applied.")
    }
}
