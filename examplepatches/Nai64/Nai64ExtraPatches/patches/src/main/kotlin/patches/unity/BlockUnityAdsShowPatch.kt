package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.noOpVoidInvoke

@Suppress("unused")
val blockUnityAdsShowPatch = bytecodePatch(
    name = "Block Unity Ads Show",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Lcom/unity3d/ads/UnityAds;",
            setOf("show"),
        )
        if (patched > 0) logger.info("Block Unity Ads Show: neutralized $patched call(s)")
        else logger.warning("Block Unity Ads Show: no matching calls found. No changes applied.")
    }
}
