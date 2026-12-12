package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.foldBooleanGetterConst

@Suppress("unused")
val forceUnityAutoReportFullyDrawnPatch = bytecodePatch(
    name = "Force Unity Auto Report Fully Drawn",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = foldBooleanGetterConst(
            "Lcom/unity3d/player/UnityPlayer;",
            setOf("getAutoReportFullyDrawnEnabled"),
            true,
        )
        if (patched > 0) logger.info("Force Unity Auto Report Fully Drawn: folded $patched call(s)")
        else logger.warning("Force Unity Auto Report Fully Drawn: no matching calls found. No changes applied.")
    }
}
