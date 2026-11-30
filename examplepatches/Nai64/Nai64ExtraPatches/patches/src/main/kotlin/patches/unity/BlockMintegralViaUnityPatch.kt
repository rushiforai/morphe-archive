package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.telemetry.blockSdkMethods

@Suppress("unused")
val blockMintegralViaUnityPatch = bytecodePatch(
    name = "Block Mintegral Ads Integration",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/mintegral/" to "Mintegral"),
            setOf(
        "init", "initialize", "configure", "start", "register", "setup", "loadAd", "showAd",
        "send", "track", "logEvent", "onEvent",
    ),
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Mintegral via Unity: neutralized $count method(s)")
        else logger.warning("Block Mintegral via Unity: no matching SDK methods found. No changes applied.")
    }
}
