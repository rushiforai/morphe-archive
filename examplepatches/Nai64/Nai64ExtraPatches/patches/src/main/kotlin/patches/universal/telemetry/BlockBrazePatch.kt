package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockBrazePatch = bytecodePatch(
    name = "Block Braze Push Analytics",
    description = "Neutralizes analytics calls so usage events never reach the vendor.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/braze" to "Braze", "Lcom/appboy" to "Braze"),
            setOf(
    "initWithContext", "startInit", "setAppId", "sendTag", "sendTags", "sendOutcome",
    "postNotification", "login", "logout", "takeOff", "configure", "init",
    "register", "setup", "setEmail", "setSMSNumber",
),
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Braze: neutralized $count method(s)")
        else logger.warning("Block Braze: no matching SDK methods found. No changes applied.")
    }
}
