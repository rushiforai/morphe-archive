package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablepopupwindowdismissPatch = bytecodePatch(
    name = "Disable Popup Window Dismiss",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/widget/PopupWindow;",
            setOf("dismiss"),
        )
        if (patched > 0) logger.info("Disable Popup Window Dismiss: neutralized $patched call(s)")
        else logger.warning("Disable Popup Window Dismiss: no matching calls found. No changes applied.")
    }
}
