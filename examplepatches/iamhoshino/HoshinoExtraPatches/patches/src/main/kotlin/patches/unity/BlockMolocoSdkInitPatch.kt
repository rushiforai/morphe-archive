package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.telemetry.blockSdkMethods

@Suppress("unused")
val blockMolocoSdkInitPatch = bytecodePatch(
    name = "Block Moloco SDK Init",
    description = "Neutralizes this SDK's entry points so its calls do nothing.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/moloco/sdk/" to "Moloco"),
            setOf(
        "init", "initialize", "configure", "start", "register", "setup", "loadAd", "showAd",
        "send", "track", "logEvent", "onEvent",
    ),
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Moloco SDK Init: neutralized $count method(s)")
        else logger.warning("Block Moloco SDK Init: no matching SDK methods found. No changes applied.")
    }
}
