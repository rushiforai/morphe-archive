package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.foldBooleanGetterConst

@Suppress("unused")
val hideUnitySplashPatch = bytecodePatch(
    name = "Hide Unity Splash",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = foldBooleanGetterConst(
            "Lcom/unity3d/player/UnityPlayer;",
            setOf("getSplashEnabled"),
            false,
        )
        if (patched > 0) logger.info("Hide Unity Splash: folded $patched call(s)")
        else logger.warning("Hide Unity Splash: no matching calls found. No changes applied.")
    }
}
