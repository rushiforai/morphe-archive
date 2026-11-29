package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableaudioroutingchangePatch = bytecodePatch(
    name = "Disable Audio Routing Change",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/media/AudioManager;",
            setOf("setSpeakerphoneOn", "setWiredHeadsetOn", "setBluetoothScoOn"),
        )
        if (patched > 0) logger.info("Disable Audio Routing Change: neutralized $patched call(s)")
        else logger.warning("Disable Audio Routing Change: no matching calls found. No changes applied.")
    }
}
