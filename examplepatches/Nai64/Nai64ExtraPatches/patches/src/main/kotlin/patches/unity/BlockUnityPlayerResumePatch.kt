package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.noOpVoidInvoke

@Suppress("unused")
val blockUnityPlayerResumePatch = bytecodePatch(
    name = "Block Unity Player Resume",
    description = "Neutralizes this SDK's calls so its tracking and delivery never run.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Lcom/unity3d/player/UnityPlayer;",
            setOf("resume"),
        )
        if (patched > 0) logger.info("Block Unity Player Resume: neutralized $patched call(s)")
        else logger.warning("Block Unity Player Resume: no matching calls found. No changes applied.")
    }
}
