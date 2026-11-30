package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockContentsquarePatch = bytecodePatch(
    name = "Block Contentsquare Session Replay",
    description = "Stops session recording calls so taps and screen content are never captured.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/contentsquare" to "Contentsquare"),
            setOf(
    "init", "start", "startWithKey", "startWithConfiguration", "startNewSession",
    "setup", "setupAndStartRecording", "register", "initialize", "initializeSdk",
    "begin", "launch", "configure",
),
            setOf(
    "startRecording", "startNewSession", "startSession", "event", "identify",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Contentsquare: neutralized $count method(s)")
        else logger.warning("Block Contentsquare: no matching SDK methods found. No changes applied.")
    }
}
