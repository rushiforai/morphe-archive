package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.telemetry.blockSdkMethods

@Suppress("unused")
val blockBidmachineViaUnityPatch = bytecodePatch(
    name = "Block BidMachine Ads Integration",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lio/bidmachine/" to "BidMachine"),
            setOf(
        "init", "initialize", "configure", "start", "register", "setup", "loadAd", "showAd",
        "send", "track", "logEvent", "onEvent",
    ),
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block BidMachine via Unity: neutralized $count method(s)")
        else logger.warning("Block BidMachine via Unity: no matching SDK methods found. No changes applied.")
    }
}
