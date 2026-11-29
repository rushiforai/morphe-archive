package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.foldBooleanGetterConst

@Suppress("unused")
val forceUnityArcoreEnabledPatch = bytecodePatch(
    name = "Force Unity ARCore Enabled",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = foldBooleanGetterConst(
            "Lcom/unity3d/player/UnityPlayer;",
            setOf("getARCoreEnabled"),
            true,
        )
        if (patched > 0) logger.info("Force Unity ARCore Enabled: folded $patched call(s)")
        else logger.warning("Force Unity ARCore Enabled: no matching calls found. No changes applied.")
    }
}
