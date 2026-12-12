package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.forceBooleanValue

@Suppress("unused")
val forceUnityAdsNormalModePatch = bytecodePatch(
    name = "Force Unity Ads Normal Mode",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceBooleanValue(
            "Lcom/unity3d/ads/UnityAds;",
            setOf("setDebugMode"),
            false,
        )
        if (patched > 0) logger.info("Force Unity Ads Normal Mode: forced $patched setter call(s)")
        else logger.warning("Force Unity Ads Normal Mode: no matching setters found. No changes applied.")
    }
}
