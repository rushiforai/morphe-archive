package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.foldBooleanGetterConst

@Suppress("unused")
val forceUnityServicesInitializedPatch = bytecodePatch(
    name = "Force Unity Services Initialized",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = foldBooleanGetterConst(
            "Lcom/unity3d/services/UnityServices;",
            setOf("isInitialized"),
            true,
        )
        if (patched > 0) logger.info("Force Unity Services Initialized: folded $patched call(s)")
        else logger.warning("Force Unity Services Initialized: no matching calls found. No changes applied.")
    }
}
