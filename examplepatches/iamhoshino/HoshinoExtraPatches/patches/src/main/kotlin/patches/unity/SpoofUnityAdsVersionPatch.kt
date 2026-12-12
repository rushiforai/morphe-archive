package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger
import patches.universal.misc.foldNoArgStringGetter

@Suppress("unused")
val spoofUnityAdsVersionPatch = bytecodePatch(
    name = "Spoof Unity Ads Version",
    default = false,
) {
    category("Unity")
    val spoofValue by stringOption(
        key = "spoofUnityAdsVersionPatch",
        title = "Value",
        default = "2026.1000.0",
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val value = (spoofValue ?: "2026.1000.0").trim().ifEmpty { "2026.1000.0" }
        val patched = foldNoArgStringGetter(
            "Lcom/unity3d/ads/UnityAds;",
            setOf("getVersion"),
            value,
        )
        if (patched > 0) logger.info("Spoof Unity Ads Version: replaced $patched call(s)")
        else logger.warning("Spoof Unity Ads Version: no matching calls found. No changes applied.")
    }
}
