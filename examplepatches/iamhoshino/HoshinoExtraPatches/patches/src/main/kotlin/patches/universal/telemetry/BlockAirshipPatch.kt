package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockAirshipPatch = bytecodePatch(
    name = "Block Airship Push Analytics",
    description = "Neutralizes analytics calls so usage events never reach the vendor.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/urbanairship" to "Airship"),
            setOf(
    "initWithContext", "startInit", "setAppId", "sendTag", "sendTags", "sendOutcome",
    "postNotification", "login", "logout", "takeOff", "configure", "init",
    "register", "setup", "setEmail", "setSMSNumber",
),
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Airship: neutralized $count method(s)")
        else logger.warning("Block Airship: no matching SDK methods found. No changes applied.")
    }
}
