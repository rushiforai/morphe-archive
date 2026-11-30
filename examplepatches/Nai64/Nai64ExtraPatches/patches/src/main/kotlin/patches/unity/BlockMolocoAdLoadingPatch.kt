package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.telemetry.blockSdkMethods

@Suppress("unused")
val blockMolocoAdLoadingPatch = bytecodePatch(
    name = "Block Moloco Ad Loading",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/moloco/sdk/xenoss/" to "Moloco Ads"),
            setOf(
        "init", "initialize", "configure", "start", "register", "setup", "loadAd", "showAd",
        "send", "track", "logEvent", "onEvent",
    ),
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Moloco Ad Loading: neutralized $count method(s)")
        else logger.warning("Block Moloco Ad Loading: no matching SDK methods found. No changes applied.")
    }
}
