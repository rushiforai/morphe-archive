package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.noOpVoidInvoke

@Suppress("unused")
val blockUnityInterstitialLoadPatch = bytecodePatch(
    name = "Block Unity Interstitial Load",
    description = "Neutralizes this SDK's calls so its tracking and delivery never run.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Lcom/unity3d/ads/InterstitialAd;",
            setOf("load"),
        )
        if (patched > 0) logger.info("Block Unity Interstitial Load: neutralized $patched call(s)")
        else logger.warning("Block Unity Interstitial Load: no matching calls found. No changes applied.")
    }
}
