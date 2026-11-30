package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.noOpVoidInvoke

@Suppress("unused")
val blockUnityInterstitialShowPatch = bytecodePatch(
    name = "Block Unity Interstitial Show",
    description = "Neutralizes this SDK's entry points so its calls do nothing.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Lcom/unity3d/ads/InterstitialAd;",
            setOf("show"),
        )
        if (patched > 0) logger.info("Block Unity Interstitial Show: neutralized $patched call(s)")
        else logger.warning("Block Unity Interstitial Show: no matching calls found. No changes applied.")
    }
}
