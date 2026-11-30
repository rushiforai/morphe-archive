package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockSmartlookPatch = bytecodePatch(
    name = "Block Smartlook Session Replay",
    description = "Stops session recording calls so taps and screen content are never captured.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/smartlook" to "Smartlook"),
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
        if (count > 0) logger.info("Block Smartlook: neutralized $count method(s)")
        else logger.warning("Block Smartlook: no matching SDK methods found. No changes applied.")
    }
}
