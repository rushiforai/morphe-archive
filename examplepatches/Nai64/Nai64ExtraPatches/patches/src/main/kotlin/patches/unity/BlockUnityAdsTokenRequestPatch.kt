package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.noOpVoidInvoke

@Suppress("unused")
val blockUnityAdsTokenRequestPatch = bytecodePatch(
    name = "Block Unity Ads Token Request",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Lcom/unity3d/ads/UnityAds;",
            setOf("getToken"),
        )
        if (patched > 0) logger.info("Block Unity Ads Token Request: neutralized $patched call(s)")
        else logger.warning("Block Unity Ads Token Request: no matching calls found. No changes applied.")
    }
}
