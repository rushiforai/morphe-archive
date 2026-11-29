package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.noOpVoidInvoke

@Suppress("unused")
val blockUnityClipboardWritePatch = bytecodePatch(
    name = "Block Unity Clipboard Write",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Lcom/unity3d/player/UnityPlayer;",
            setOf("setClipboardText"),
        )
        if (patched > 0) logger.info("Block Unity Clipboard Write: neutralized $patched call(s)")
        else logger.warning("Block Unity Clipboard Write: no matching calls found. No changes applied.")
    }
}
