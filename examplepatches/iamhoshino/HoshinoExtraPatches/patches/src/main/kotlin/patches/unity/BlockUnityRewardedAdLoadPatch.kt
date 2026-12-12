package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.noOpVoidInvoke

@Suppress("unused")
val blockUnityRewardedAdLoadPatch = bytecodePatch(
    name = "Block Unity Rewarded Ad Load",
    description = "Neutralizes ad SDK calls so ads never initialize or load.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Lcom/unity3d/ads/RewardedAd;",
            setOf("load"),
        )
        if (patched > 0) logger.info("Block Unity Rewarded Ad Load: neutralized $patched call(s)")
        else logger.warning("Block Unity Rewarded Ad Load: no matching calls found. No changes applied.")
    }
}
