package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.noOpVoidInvoke

@Suppress("unused")
val blockUnityPlayerQuitPatch = bytecodePatch(
    name = "Block Unity Player Quit",
    description = "Neutralizes this SDK's calls so its tracking and delivery never run.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Lcom/unity3d/player/UnityPlayer;",
            setOf("quit", "kill"),
        )
        if (patched > 0) logger.info("Block Unity Player Quit: neutralized $patched call(s)")
        else logger.warning("Block Unity Player Quit: no matching calls found. No changes applied.")
    }
}
