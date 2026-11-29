package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.foldBooleanGetterConst

@Suppress("unused")
val forceUnityServicesSupportedPatch = bytecodePatch(
    name = "Force Unity Services Supported",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = foldBooleanGetterConst(
            "Lcom/unity3d/services/UnityServices;",
            setOf("isSupported"),
            true,
        )
        if (patched > 0) logger.info("Force Unity Services Supported: folded $patched call(s)")
        else logger.warning("Force Unity Services Supported: no matching calls found. No changes applied.")
    }
}
