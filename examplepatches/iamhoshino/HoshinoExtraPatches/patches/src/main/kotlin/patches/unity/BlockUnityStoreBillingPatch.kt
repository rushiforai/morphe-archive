package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.telemetry.blockSdkMethods

@Suppress("unused")
val blockUnityStoreBillingPatch = bytecodePatch(
    name = "Block Unity Store Billing",
    description = "Neutralizes this SDK's calls so its tracking and delivery never run.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/unity3d/services/store/" to "Unity Store"),
            setOf(
        "init", "initialize", "configure", "start", "register", "setup", "loadAd", "showAd",
        "send", "track", "logEvent", "onEvent",
    ),
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Unity Store Billing: neutralized $count method(s)")
        else logger.warning("Block Unity Store Billing: no matching SDK methods found. No changes applied.")
    }
}
