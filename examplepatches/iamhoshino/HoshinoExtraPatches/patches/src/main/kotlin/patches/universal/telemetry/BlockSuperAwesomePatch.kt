package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockSuperAwesomePatch = bytecodePatch(
    name = "Block SuperAwesome Ads",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Ltv/superawesome" to "SuperAwesome"),
            setOf(
    "init", "initialize", "configure", "start", "register", "setup",
),
            setOf(
    "init", "initialize", "start", "loadAd", "showAd",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block SuperAwesome: neutralized $count method(s)")
        else logger.warning("Block SuperAwesome: no matching SDK methods found. No changes applied.")
    }
}
