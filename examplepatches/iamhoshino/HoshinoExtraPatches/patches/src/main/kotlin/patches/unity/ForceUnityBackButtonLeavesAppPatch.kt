package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.forceBooleanValue

@Suppress("unused")
val forceUnityBackButtonLeavesAppPatch = bytecodePatch(
    name = "Force Unity Back Button Leaves App",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = forceBooleanValue(
            "Lcom/unity3d/player/UnityPlayer;",
            setOf("setBackButtonLeavesApp"),
            true,
        )
        if (patched > 0) logger.info("Force Unity Back Button Leaves App: forced $patched setter call(s)")
        else logger.warning("Force Unity Back Button Leaves App: no matching setters found. No changes applied.")
    }
}
