package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockOneSignalPatch = bytecodePatch(
    name = "Block OneSignal Push Analytics",
    description = "Neutralizes analytics calls so usage events never reach the vendor.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/onesignal" to "OneSignal"),
            setOf(
    "initWithContext", "startInit", "setAppId", "sendTag", "sendTags", "sendOutcome",
    "postNotification", "login", "logout", "takeOff", "configure", "init",
    "register", "setup", "setEmail", "setSMSNumber",
),
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block OneSignal: neutralized $count method(s)")
        else logger.warning("Block OneSignal: no matching SDK methods found. No changes applied.")
    }
}
