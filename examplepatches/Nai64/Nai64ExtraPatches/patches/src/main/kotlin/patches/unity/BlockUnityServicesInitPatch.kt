package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.noOpVoidInvoke

@Suppress("unused")
val blockUnityServicesInitPatch = bytecodePatch(
    name = "Block Unity Services Init",
    description = "Neutralizes this SDK's entry points so its calls do nothing.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Lcom/unity3d/services/UnityServices;",
            setOf("initialize"),
        )
        if (patched > 0) logger.info("Block Unity Services Init: neutralized $patched call(s)")
        else logger.warning("Block Unity Services Init: no matching calls found. No changes applied.")
    }
}
