package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.noOpVoidInvoke

@Suppress("unused")
val blockUnityScreenBrightnessSetPatch = bytecodePatch(
    name = "Block Unity Screen Brightness Set",
    description = "Neutralizes this SDK's calls so its tracking and delivery never run.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Lcom/unity3d/player/UnityPlayer;",
            setOf("setScreenBrightness"),
        )
        if (patched > 0) logger.info("Block Unity Screen Brightness Set: neutralized $patched call(s)")
        else logger.warning("Block Unity Screen Brightness Set: no matching calls found. No changes applied.")
    }
}
