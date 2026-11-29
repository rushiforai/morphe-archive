package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablemicrophonemutePatch = bytecodePatch(
    name = "Disable Microphone Mute",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/AudioManager;",
            setOf("setMicrophoneMute"),
        )
        if (patched > 0) logger.info("Disable Microphone Mute: neutralized $patched call(s)")
        else logger.warning("Disable Microphone Mute: no matching calls found. No changes applied.")
    }
}
