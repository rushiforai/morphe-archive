package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.foldBooleanGetterConst

@Suppress("unused")
val forceUnityAdsNotInitializedPatch = bytecodePatch(
    name = "Force Unity Ads Not Initialized",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = foldBooleanGetterConst(
            "Lcom/unity3d/ads/UnityAds;",
            setOf("isInitialized"),
            false,
        )
        if (patched > 0) logger.info("Force Unity Ads Not Initialized: folded $patched call(s)")
        else logger.warning("Force Unity Ads Not Initialized: no matching calls found. No changes applied.")
    }
}
