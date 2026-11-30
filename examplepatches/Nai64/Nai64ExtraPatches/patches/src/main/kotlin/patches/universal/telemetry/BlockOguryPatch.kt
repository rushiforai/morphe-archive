package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockOguryPatch = bytecodePatch(
    name = "Block Ogury Ads",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/ogury" to "Ogury"),
            setOf(
    "init", "initialize", "configure", "start", "register", "setup",
),
            setOf(
    "init", "initialize", "start", "loadAd", "showAd",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Ogury: neutralized $count method(s)")
        else logger.warning("Block Ogury: no matching SDK methods found. No changes applied.")
    }
}
