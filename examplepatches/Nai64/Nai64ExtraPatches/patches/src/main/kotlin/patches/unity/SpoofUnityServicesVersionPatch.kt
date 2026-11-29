package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger
import patches.universal.misc.foldNoArgStringGetter

@Suppress("unused")
val spoofUnityServicesVersionPatch = bytecodePatch(
    name = "Spoof Unity Services Version",
    default = false,
) {
    category("Unity")
    val spoofValue by stringOption(
        key = "spoofUnityServicesVersionPatch",
        title = "Value",
        default = "1.0.0",
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val value = (spoofValue ?: "1.0.0").trim().ifEmpty { "1.0.0" }
        val patched = foldNoArgStringGetter(
            "Lcom/unity3d/services/UnityServices;",
            setOf("getVersion"),
            value,
        )
        if (patched > 0) logger.info("Spoof Unity Services Version: replaced $patched call(s)")
        else logger.warning("Spoof Unity Services Version: no matching calls found. No changes applied.")
    }
}
