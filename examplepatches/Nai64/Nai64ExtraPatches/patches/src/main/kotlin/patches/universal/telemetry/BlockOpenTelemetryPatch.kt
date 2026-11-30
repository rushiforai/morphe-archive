package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockOpenTelemetryPatch = bytecodePatch(
    name = "Block OpenTelemetry Traces",
    description = "Neutralizes performance monitoring calls so traces never upload.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lio/opentelemetry" to "OpenTelemetry"),
            setOf(
    "init", "start", "launch", "register", "setup", "configure", "initialize",
    "send", "reportException", "logException",
),
            setOf(
    "send", "reportException", "logException", "logMessage", "start",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block OpenTelemetry: neutralized $count method(s)")
        else logger.warning("Block OpenTelemetry: no matching SDK methods found. No changes applied.")
    }
}
