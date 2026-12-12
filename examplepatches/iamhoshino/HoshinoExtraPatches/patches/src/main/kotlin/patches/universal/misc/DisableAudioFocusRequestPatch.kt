package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableAudioFocusRequestPatch = bytecodePatch(
    name = "Disable Audio Focus Request",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/AudioManager;",
            setOf("requestAudioFocus", "abandonAudioFocus"),
        )
        if (patched > 0) logger.info("Disable Audio Focus Request: neutralized $patched call(s)")
        else logger.warning("Disable Audio Focus Request: no matching calls found. No changes applied.")
    }
}
