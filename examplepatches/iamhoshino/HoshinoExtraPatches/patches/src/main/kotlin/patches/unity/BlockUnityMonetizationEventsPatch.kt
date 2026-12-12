package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.telemetry.blockSdkMethods

@Suppress("unused")
val blockUnityMonetizationEventsPatch = bytecodePatch(
    name = "Block Unity Monetization Events",
    description = "Neutralizes analytics calls so usage events never reach the vendor.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/unity3d/services/monetization/" to "Unity Monetization"),
            setOf(
        "init", "initialize", "configure", "start", "register", "setup", "loadAd", "showAd",
        "send", "track", "logEvent", "onEvent",
    ),
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Unity Monetization Events: neutralized $count method(s)")
        else logger.warning("Block Unity Monetization Events: no matching SDK methods found. No changes applied.")
    }
}
