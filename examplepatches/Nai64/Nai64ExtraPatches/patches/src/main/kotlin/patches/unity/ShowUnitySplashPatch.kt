package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.foldBooleanGetterConst

@Suppress("unused")
val showUnitySplashPatch = bytecodePatch(
    name = "Show Unity Splash",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = foldBooleanGetterConst(
            "Lcom/unity3d/player/UnityPlayer;",
            setOf("getSplashEnabled"),
            true,
        )
        if (patched > 0) logger.info("Show Unity Splash: folded $patched call(s)")
        else logger.warning("Show Unity Splash: no matching calls found. No changes applied.")
    }
}
