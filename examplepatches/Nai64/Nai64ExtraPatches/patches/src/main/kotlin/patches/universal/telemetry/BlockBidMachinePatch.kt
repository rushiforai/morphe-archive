package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockBidMachinePatch = bytecodePatch(
    name = "Block BidMachine Ads",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lio/bidmachine" to "BidMachine"),
            setOf(
    "init", "initialize", "configure", "start", "register", "setup",
),
            setOf(
    "init", "initialize", "start", "loadAd", "showAd",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block BidMachine: neutralized $count method(s)")
        else logger.warning("Block BidMachine: no matching SDK methods found. No changes applied.")
    }
}
